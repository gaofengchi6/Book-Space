package com.example.myapplication.data

import android.content.Context
import com.example.myapplication.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode
import java.io.File
import java.io.OutputStreamWriter

sealed class ParseProgress {
    data class Message(val text: String) : ParseProgress()
    data class Percent(val value: Int) : ParseProgress()
    object Done : ParseProgress()
}

sealed class ParseResult {
    data class Progress(val progress: ParseProgress) : ParseResult()
    data class Success(val title: String, val author: String?, val chapters: List<File>) : ParseResult()
    data class Failure(val throwable: Throwable) : ParseResult()
}

class HtmlBookParser(private val context: Context) {
    /**
     * Parse all HTML files under extractedFolder and extract chapters to new html files
     */
    fun parseBookFolder(
        extractedFolder: File,
        chaptersDir: File
    ): Flow<ParseResult> = flow {
        emit(ParseResult.Progress(ParseProgress.Message(context.getString(R.string.msg_starting_parsing))))

        try {
            // Find HTML files
            val htmlFiles = extractedFolder.walkTopDown()
                .filter { it.isFile && it.extension.lowercase() in setOf("html", "htm") }
                .toList()

            if (htmlFiles.isEmpty()) {
                throw IllegalStateException("No HTML files found in extracted folder: ${extractedFolder.absolutePath}")
            }

            // Choose main HTML file
            val main = htmlFiles.firstOrNull {
                it.nameWithoutExtension.equals("index", true)
            } ?: htmlFiles.first()

            emit(ParseResult.Progress(ParseProgress.Message(context.getString(R.string.msg_parsing_main_file, main.name))))

            val doc: Document = Jsoup.parse(main, "UTF-8")

            // Extract title and author
            val extractedTitle = doc.selectFirst("title")?.text()?.trim()
                ?: doc.selectFirst("h1")?.text()?.trim()
                ?: main.nameWithoutExtension

            val title = cleanTitle(extractedTitle)


            val author = doc.select("meta[name=author]").firstOrNull()?.attr("content")
                ?: doc.selectFirst("p:matchesOwn((?i)author)")?.text()

            emit(ParseResult.Progress(ParseProgress.Message(context.getString(R.string.msg_found_book, title, author ?: "Unknown"))))

            // Prepare chapters directory
            if (!chaptersDir.exists()) chaptersDir.mkdirs()
            val chapters = extractChapters(doc, title)
            emit(ParseResult.Progress(ParseProgress.Message(context.getString(R.string.msg_found_chapters, chapters.size))))

            if (chapters.isEmpty()) {
                // Single chapter for entire content
                emit(ParseResult.Progress(ParseProgress.Message(context.getString(R.string.msg_creating_single_chapter))))
                val bodyHtml = doc.body().html()
                val file = File(chaptersDir, "chapter_1.html")
                writeHtmlFile(file, "<h1>${escape(title)}</h1>\n$bodyHtml")
                emit(ParseResult.Success(
                    title = title,
                    author = author,
                    chapters = listOf(file)
                ))
                emit(ParseResult.Progress(ParseProgress.Done))
                return@flow
            }

            val chaptersFiles = mutableListOf<File>()
            for ((index, chapter) in chapters.withIndex()) {
                emit(ParseResult.Progress(ParseProgress.Message(context.getString(R.string.msg_processing_chapter, index + 1, chapters.size, chapter.title.take(50)))))

                val chapterFile = File(chaptersDir, "chapter_${index + 1}.html")
                writeHtmlFile(chapterFile, chapter.content)
                chaptersFiles.add(chapterFile)
                val percent = ((index + 1).toFloat() / chapters.size * 100).toInt()
                emit(ParseResult.Progress(ParseProgress.Percent(percent)))
            }

            emit(ParseResult.Success(
                title = title,
                author = author,
                chapters = chaptersFiles
            ))
            emit(ParseResult.Progress(ParseProgress.Done))

        } catch (t: Throwable) {
            emit(ParseResult.Failure(t))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Chapter extraction that handles various HTML structures (with div && chapter class or with headers)
     */
    private fun extractChapters(doc: Document, bookTitle: String): List<Chapter> {
        val chapters = mutableListOf<Chapter>()

        // Look for chapter markers
        var chapterElements = findChapterElements(doc)
        // Debug: see what we found (in case there's unhandled cases from other books that haven't been tested)
        debugChapterDetection(chapterElements)
        chapterElements = chapterElements.filter {
            val text = it.text().trim()
            !(text.equals("CONTENTS", true) || text.equals("LIST OF ILLUSTRATIONS", true)|| text.length < 10) // handle table of content
        }
        // Debug: see what remains after filtering, to be removed later
        println("After filtering: ${chapterElements.size} chapters")

        if (chapterElements.isNotEmpty()) {
            // Process chapters based on found markers
            for ((index, chapterStart) in chapterElements.withIndex()) {
                val chapterContent = extractChapterContentFromMarker(chapterStart, index, chapterElements)
                if (chapterContent.isNotBlank()) {
                    val title = extractChapterTitle(chapterStart) ?: "Chapter ${index + 1}"
                    chapters.add(Chapter(title, chapterContent))
                }
            }
        } else {
            // Fallback to heading-based
            val headings = doc.select("h1, h2, h3, h4, h5, h6").filter {isLikelyChapterHeading(it, bookTitle) }
            for ((index, heading) in headings.withIndex()) {
                val chapterContent = extractChapterContentFromHeading(heading, index, headings)
                val title = extractChapterTitle(heading) ?: "Chapter ${index + 1}"
                chapters.add(Chapter(title, chapterContent))
            }
        }

        return chapters
    }

    /**
     * Find potential chapter starting elements
     */
    private fun findChapterElements(doc: Document): List<Element> {
        val candidates = mutableListOf<Element>()
        // find all potential chapter markers
        val allPotential = mutableListOf<Element>()
        //Look for header divs with chapter content
        val headerDivs = doc.select("div.header").filter {
            it.text().contains("CHAPTER", ignoreCase = true)
        }
        allPotential.addAll(headerDivs)

        // Look for h2 elements with chapter content
        val h2Elements = doc.select("h2").filter {
            it.text().contains("CHAPTER", ignoreCase = true)
        }
        allPotential.addAll(h2Elements)
        // Additional selectors
        val additionalSelectors = listOf(
            ".chapter",
            "div.chapter",
            "[class*='chapter']",
            ".nobreak",
            "p.chapter"
        )
        additionalSelectors.forEach { selector ->
            try {
                allPotential.addAll(doc.select(selector))
            } catch (e: Exception) {
                // Ignore invalid selectors
            }
        }

        //filter out duplicates, if we have both a div.header and its child h2, take the div.header
        val seenTexts = mutableSetOf<String>()
        for (element in allPotential) {
            val text = element.text().trim()

            // skip if we've already seen this chapter title
            if (text in seenTexts) continue

            // Check if this element is a child of another candidate
            val parentCandidate = element.parents().firstOrNull { parent ->
                allPotential.contains(parent) && parent != element
            }

            if (parentCandidate != null) {
                // if the element is a child of another candidate, take the parent
                if (parentCandidate !in candidates){
                    candidates.add(parentCandidate)
                    seenTexts.add(parentCandidate.text().trim())
                }
            } else {
                // a top-level candidate
                candidates.add(element)
                seenTexts.add(text)
            }
        }

        // Final filtering
        return candidates.distinctBy { it.outerHtml()}
            .filter { isLikelyChapterMarker(it) }
            .sortedBy { doc.childNodes().indexOf(it) } // Sort by document order
    }

    private fun isLikelyChapterMarker(element: Element): Boolean {
        val text = element.text().trim()
        if (text.isBlank()) return false

        // Check for chapter patterns in text
        val chapterPatterns = listOf(
            Regex("""CHAPTER\s+[IVXLCDM]+""", RegexOption.IGNORE_CASE),
            Regex("""Chapter\s+[IVXLCDM]+""", RegexOption.IGNORE_CASE),
            Regex("""CHAPTER\s+[A-Z]""", RegexOption.IGNORE_CASE),
            Regex("""Chapter\s+\d+""", RegexOption.IGNORE_CASE),
            Regex("""\b[IVXLCDM]+\.\s+[A-Z]"""),
            Regex("""^\d+\.\s+[A-Z]""")
        )

        val isChapter = chapterPatterns.any { it.containsMatchIn(text) } ||
                text.contains("CHAPTER", ignoreCase = true) ||
                element.hasClass("chapter") ||
                element.className().contains("chapter", ignoreCase = true) ||
                (element.hasClass("header") && element.select("h2:contains(CHAPTER)").isNotEmpty())
        // exclude very short texts that might be false positives
        return isChapter && text.length > 10
    }

    /**
     * Check if a heading is likely a chapter
     */
    private fun isLikelyChapterHeading(heading: Element, bookTitle: String): Boolean {
        val text = heading.text().trim()
        if (text.equals(bookTitle, ignoreCase = true)) return false
        if (text.length > 100) return false // Too long for a chapter title

        return isLikelyChapterMarker(heading) ||
                heading.tagName().matches(Regex("h[12]")) || // h1 or h2 are more likely chapter titles
                text.matches(Regex("""CHAPTER\s+.*""", RegexOption.IGNORE_CASE))
    }

    /**
     * Extract chapter title from an element
     */
    private fun extractChapterTitle(element: Element): String? {
        var title = element.html().trim()
        if (title.isBlank()) return null

        // For headings with <br> tags, replace them with spaces to ensure correct title
        title = title.replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), " ")

        //extract text but preserve important formatting
        val doc = Jsoup.parseBodyFragment(title)
        val cleanTitle = doc.body().text().trim()

        if (cleanTitle.isBlank()) return null
        var result = cleanTitle.replace(Regex("""\s+"""), " ") // Normalize whitespace
        result = result.replace(Regex("""^CHAPTER\s+""", RegexOption.IGNORE_CASE), "")
        result = result.replace(Regex("""^[IVXLCDM]+\.?\s*-\s*"""), "") // Roman numerals with dash
        result = result.replace(Regex("""^[IVXLCDM]+\.?\s*"""), "") // Roman numerals
        result = result.replace(Regex("""^\d+\.?\s*-\s*"""), "") // Arabic numerals with dash
        result = result.replace(Regex("""^\d+\.?\s*"""), "") // Arabic numerals
        return result.trim().takeIf { it.isNotBlank() } ?: cleanTitle
    }

    /**
     * Extract chapter content starting from a chapter marker
     */
    private fun extractChapterContentFromMarker(
        chapterStart: Element,
        index: Int,
        allMarkers: List<Element>
    ): String {
        val sb = StringBuilder()

        // handle both h2 directly and div.header containing h2
        val titleElement = if (chapterStart.hasClass("header")){
            chapterStart.select("h2").firstOrNull() ?: chapterStart
        } else {
            chapterStart
        }

        val title = extractChapterTitle(titleElement) ?: "Chapter ${index + 1}"
        sb.append("<h1>").append(escape(title)).append("</h1>\n")

        // Find the next chapter marker in document order
        val nextMarker = allMarkers.getOrNull(index + 1)
        // Start collecting from the element after the current chapter marker
        var currentElement: Element? = chapterStart.nextElementSibling()
        // Collect content until we reach the next chapter marker OR the end
        while (currentElement != null) {
            // Stop if we hit the next chapter marker
            if (currentElement == nextMarker) {
                break
            }

            // Also stop if this element is any chapter marker (except our starting one)
            if (currentElement != chapterStart && allMarkers.contains(currentElement)) {
                break
            }
            // Include the element if it passes our filters
            if (shouldIncludeElement(currentElement)) {
                sb.append(currentElement.outerHtml()).append("\n")
            }
            // Move to the next sibling
            currentElement = currentElement.nextElementSibling()
        }

        return sb.toString()
    }


    /**
     * Extract chapter content from a heading
     */
    private fun extractChapterContentFromHeading(
        heading: Element,
        index: Int,
        allHeadings: List<Element>
    ): String {
        val sb = StringBuilder()
        val title = extractChapterTitle(heading) ?: "Chapter ${index + 1}"
        sb.append("<h1>").append(escape(title)).append("</h1>\n")

        val nextHeading = allHeadings.getOrNull(index + 1)

        // Include the heading itself
        if (shouldIncludeElementContent(heading)) {
            sb.append(heading.outerHtml()).append("\n")
        }
        // Collect all elements after this heading until the next heading
        var currentElement = heading.nextElementSibling()
        while (currentElement != null && currentElement != nextHeading) {
            if (shouldIncludeElement(currentElement)) {
                sb.append(currentElement.outerHtml()).append("\n")
            }
            currentElement = currentElement.nextElementSibling()
        }

        return sb.toString()
    }
    /**
     * Check if an element should be included in chapter content
     */
    private fun shouldIncludeElement(element: Element): Boolean {
        // don't include other chapter markers
        if (isLikelyChapterMarker(element)){
            return false
        }
        // don't include empty elements
        if (element.text().isBlank() && element.children().isEmpty()) {
            return false
        }
        // don't include elements that are parent of chapter markers
        element.children().forEach { child ->
            if (isLikelyChapterMarker(child)){
                return false
            }
        }
        return true
    }
    /**
     * Debug method to log what chapters are being detected (in case there's unhandled situation)
     */
    private fun debugChapterDetection(chapterElements: List<Element>) {
        println("Found ${chapterElements.size} potential chapters:")
        chapterElements.forEachIndexed {index, element ->
            val text = element.text().take(50)
            val tag = element.tagName()
            val classes = element.className()
            println("$index: [$tag] [$classes] '$text'")
        }
    }

    /**
     * Check if we should include the content of a chapter marker element itself
     */
    private fun shouldIncludeElementContent(element: Element): Boolean {
        val tag = element.tagName()
        val text = element.text().trim()
        // always include heading elements (h1-h6) as they contain the actual chapter title
        if (tag.matches(Regex("h[1-6]"))) {
            return true
        }

        // Include elements that have substantial content beyond just being a marker
        if (text.length > 20 || element.children().isNotEmpty()) {
            return true
        }

        return false
    }


    /**
     * Write HTML content to file with proper structure
     */
    private fun writeHtmlFile(target: File, bodyHtml: String) {
        target.outputStream().use { fos ->
            OutputStreamWriter(fos, Charsets.UTF_8).use { writer ->
                writer.write("""<!DOCTYPE html>
                    <html lang="en">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>Chapter</title>
                        
                    </head>
                    <body>
                    """)
                writer.write(bodyHtml)
                writer.write("</body>\n</html>")
                writer.flush()
            }
        }
    }

    /**
     * handle special characters
     */
    private fun escape(s: String): String {
        val textNode = TextNode(s)
        return textNode.outerHtml()
    }

    /**
     * Data class to hold chapter information (to me removed after room db implementation)
     */
    private data class Chapter(val title: String, val content: String)

    /**
     * Clean the title display
     */
    private fun cleanTitle(extractedText: String): String {
        var title = extractedText

        // to keep it short, remove the "The project gutenberg ebook of" from book title
        title = title.replace(Regex("""^The Project Gutenberg.*?eBook of\s+""", RegexOption.IGNORE_CASE), "")
        title = title.replace(Regex("""^Project Gutenberg.*?eBook of\s+""", RegexOption.IGNORE_CASE), "")
        title = title.replace(Regex("""^The Project Gutenberg's eBook of\s+""", RegexOption.IGNORE_CASE), "")

        // NOTE: For most of the books so far, the author credit ends with a period and
        //       then the snippet start. Feel free to change it if goes against certain book
        // EX:  Progress: Found book: The Project Gutenberg eBook of A Christmas Carol, by Charles Dickens. by Much they saw, and far they went, and many homes
        val removeAfterPeriodAuthor = Regex("""\.\s+by\s+""", RegexOption.IGNORE_CASE)

        // remove description snippet from text
        if (removeAfterPeriodAuthor.containsMatchIn(title)) {
            title = title.substringBefore(removeAfterPeriodAuthor.find(title)!!.value)
        }else{
            // a variant of the remove that happens if instead there was no period to separate the snippet
            // EX: Progress: Found book: Jo's Boys, by Louisa M. Alcott by 'There ought to be a law to protect unfortunate authors,' said Mrs Jo
            val removeAfterAuthorBy = title.split(Regex("""\s+by\s+""", RegexOption.IGNORE_CASE))
            if (removeAfterAuthorBy.size > 2) {
                title = "${removeAfterAuthorBy[0]} by ${removeAfterAuthorBy[1]}"
            }
        }

        return title.trim()
    }
}
package com.example.myapplication.data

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

class HtmlBookParser {

    /**
     * Parse all HTML files under extractedFolder and extract chapters to new html files
     */
    fun parseBookFolder(
        extractedFolder: File,
        chaptersDir: File
    ): Flow<ParseResult> = flow {
        emit(ParseResult.Progress(ParseProgress.Message("Starting parsing...")))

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

            emit(ParseResult.Progress(ParseProgress.Message("Parsing main file: ${main.name}")))

            val doc: Document = Jsoup.parse(main, "UTF-8")

            // Extract title and author
            val title = doc.selectFirst("title")?.text()?.trim()
                ?: doc.selectFirst("h1")?.text()?.trim()
                ?: main.nameWithoutExtension

            val author = doc.select("meta[name=author]").firstOrNull()?.attr("content")
                ?: doc.selectFirst("p:matchesOwn((?i)author)")?.text()

            emit(ParseResult.Progress(ParseProgress.Message("Found book: $title by ${author ?: "Unknown"}")))

            // Prepare chapters directory
            if (!chaptersDir.exists()) chaptersDir.mkdirs()
            val chapters = extractChapters(doc, title)
            emit(ParseResult.Progress(ParseProgress.Message("Found ${chapters.size} chapters")))

            if (chapters.isEmpty()) {
                // Single chapter for entire content
                emit(ParseResult.Progress(ParseProgress.Message("Creating single chapter...")))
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
                emit(ParseResult.Progress(ParseProgress.Message("Processing chapter ${index + 1}/${chapters.size}: ${chapter.title.take(50)}...")))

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
     * Improved chapter extraction that handles various HTML structures
     */
    private fun extractChapters(doc: Document, bookTitle: String): List<Chapter> {
        val chapters = mutableListOf<Chapter>()

        // Look for explicit chapter markers with various patterns
        val chapterElements = findChapterElements(doc)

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
            val headings = doc.select("h1, h2, h3, h4, h5, h6, .chapter, [class*='chapter']")
            if (headings.isNotEmpty()) {
                for ((index, heading) in headings.withIndex()) {
                    if (isLikelyChapterHeading(heading, bookTitle)) {
                        val chapterContent = extractChapterContentFromHeading(heading)
                        val title = extractChapterTitle(heading) ?: "Chapter ${index + 1}"
                        chapters.add(Chapter(title, chapterContent))
                    }
                }
            }
        }

        return chapters
    }

    /**
     * Find potential chapter starting elements
     */
    private fun findChapterElements(doc: Document): List<Element> {
        val candidates = mutableListOf<Element>()

        // Look for various chapter marker patterns
        val selectors = listOf(
            "h1, h2, h3", // Standard headings
            "[class*='chapter']", // Elements with "chapter" in class
            ".chapter", // Specific chapter class
            "h2:contains(CHAPTER)", // Headings containing "CHAPTER"
            "h2:contains(Chapter)", // Headings containing "Chapter"
            ".nobreak", // No-break class often used for chapter titles
            "div.chapter", // Chapter divs
            "h2 br", // Headings with line breaks (like "CHAPTER I<br> THE AEROPLANE")
        )

        selectors.forEach { selector ->
            candidates.addAll(doc.select(selector))
        }

        // Remove duplicates and filter unlikely candidates
        return candidates.distinct().filter { isLikelyChapterMarker(it) }
    }

    /**
     * Check if an element is likely a chapter marker
     */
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

        return chapterPatterns.any { it.containsMatchIn(text) } ||
                text.contains("CHAPTER", ignoreCase = true) ||
                element.hasClass("chapter") ||
                element.className().contains("chapter", ignoreCase = true)
    }

    /**
     * Check if a heading is likely a chapter title (not a subsection)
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
        var title = element.text().trim()
        if (title.isBlank()) return null

        // Clean up the title
        title = title.replace(Regex("""\s+"""), " ") //  whitespace
        title = title.replace(Regex("""^CHAPTER\s+""", RegexOption.IGNORE_CASE), "") // Remove "CHAPTER" prefix
        title = title.replace(Regex("""^[IVXLCDM]+\.?\s*"""), "") // remove Roman numerals
        title = title.replace(Regex("""^\d+\.?\s*"""), "") // Remove Arabic numerals

        return title.trim().takeIf { it.isNotBlank() } ?: element.text().trim()
    }

    /**
     * Extract chapter content starting from a chapter marker
     */
    /**
     * Extract chapter content starting from a chapter marker
     */
    private fun extractChapterContentFromMarker(
        chapterStart: Element,
        index: Int,
        allMarkers: List<Element>
    ): String {
        val sb = StringBuilder()
        val title = extractChapterTitle(chapterStart) ?: "Chapter ${index + 1}"
        sb.append("<h1>").append(escape(title)).append("</h1>\n")

        // case 1: chapter is a wrapped in div
        if (chapterStart.hasClass("chapter") || chapterStart.className().contains("chapter", ignoreCase = true)) {
            // Get everything inside the div
            val innerHtml = chapterStart.html().trim()
            if (innerHtml.isNotBlank()) {
                sb.append(innerHtml)
                return sb.toString()
            }
        }

        // case 2: standard heading marker like h1, h2
        val nextMarker = allMarkers.getOrNull(index + 1)
        val elementsBetween = mutableListOf<Element>()

        var currentElement = chapterStart.nextElementSibling()
        while (currentElement != null) {
            // stop when we hit the next chapter marker
            if (nextMarker != null && currentElement == nextMarker) break

            // append if it's not another heading or chapter title
            if (!isLikelyChapterMarker(currentElement)) {
                elementsBetween.add(currentElement)
            }
            currentElement = currentElement.nextElementSibling()
        }

        // Add collected HTML
        elementsBetween.forEach { sb.append(it.outerHtml()).append("\n") }

        // If no body content found, try fallback: include next few paragraphs
        if (elementsBetween.isEmpty()) {
            val fallbackParagraphs = chapterStart.parent()?.select("p")?.take(5)
            fallbackParagraphs?.forEach { sb.append(it.outerHtml()).append("\n") }
        }

        return sb.toString()
    }


    /**
     * Extract chapter content from a heading
     */
    private fun extractChapterContentFromHeading(heading: Element): String {
        val sb = StringBuilder()
        val title = extractChapterTitle(heading) ?: heading.text().trim()
        sb.append("<h1>").append(escape(title)).append("</h1>\n")

        val headingLevel = heading.tagName().takeLast(1).toIntOrNull() ?: 2
        var current = heading.nextElementSibling()
        while (current != null) {
            if (isHeadingElement(current)) {
                val nextLevel = current.tagName().takeLast(1).toIntOrNull() ?: 2
                if (nextLevel <= headingLevel) break
            }
            sb.append(current.outerHtml()).append("\n")
            current = current.nextElementSibling()
        }

        return sb.toString()
    }


    /**
     * Check if element is a heading
     */
    private fun isHeadingElement(element: Element): Boolean {
        return element.tagName().matches(Regex("h[1-6]", RegexOption.IGNORE_CASE))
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
}
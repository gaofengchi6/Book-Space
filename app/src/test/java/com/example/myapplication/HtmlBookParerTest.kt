package com.example.myapplication

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import com.example.myapplication.data.*

// Test Methods in Parser
@OptIn(ExperimentalCoroutinesApi::class)
class HtmlBookParserTest {

    private lateinit var context: Context
    private lateinit var tempDir: File
    private lateinit var parser: HtmlBookParser

    // Test setup
    @Before
    fun setup() {
        context = mockk()
        every { context.getString(any()) } returns "message"
        every { context.getString(any(), *anyVararg()) } returns "formatted message"
        val tempPath = kotlin.io.path.createTempDirectory("htmlBookTest")
        tempDir = tempPath.toFile()
        parser = HtmlBookParser(context)
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
    }


    @Test
    fun `parseBookFolder emits success with multiple chapters`() = runTest {
        val extractedFolder = File(tempDir, "book")
        val chaptersDir = File(tempDir, "chapters")
        extractedFolder.mkdirs()
        val htmlFile = File(extractedFolder, "index.html")
        htmlFile.writeText("""
            <html>
              <head><title>My Book</title><meta name="author" content="Me"></head>
              <body>
                <div class="header"><h2>CHAPTER I</h2></div>
                <p>First content</p>
                <div class="header"><h2>CHAPTER II</h2></div>
                <p>Second content</p>
              </body>
            </html>
        """.trimIndent())

        val results = parser.parseBookFolder(extractedFolder, chaptersDir).toList()

        assertTrue(results.any { it is ParseResult.Success })
        val success = results.filterIsInstance<ParseResult.Success>().first()
        assertEquals("My Book", success.title)
        assertEquals("Me", success.author)
        assertEquals(2, success.chapters.size)
        assertTrue(success.chapters.all { it.exists()})
    }

    @Test
    fun `parseBookFolder handles no HTML files`() = runTest {
        val folder = File(tempDir, "empty").apply { mkdirs() }
        val chaptersDir = File(tempDir, "chapDir")
        val results = parser.parseBookFolder(folder, chaptersDir).toList()
        val failure = results.filterIsInstance<ParseResult.Failure>().first()
        assertTrue(failure.throwable is IllegalStateException)
    }

    @Test
    fun `parseBookFolder handles single HTML with no chapters`() = runTest {
        val folder = File(tempDir, "single").apply { mkdirs() }
        val chaptersDir = File(tempDir, "chapters")
        val htmlFile = File(folder, "index.html")
        htmlFile.writeText("<html><head><title>Single</title></head><body><p>No chapters</p></body></html>")
        val results = parser.parseBookFolder(folder, chaptersDir).toList()

        val success = results.filterIsInstance<ParseResult.Success>().first()
        assertEquals(1, success.chapters.size)
        assertTrue(success.chapters.first().readText().contains("Single"))
    }

    @Test
    fun `parseBookFolder emits failure on unexpected exception`() = runTest {
        val parserSpy = HtmlBookParser(context)
        val results = parserSpy.parseBookFolder(File("nonexistent"), File("unused")).toList()
        assertTrue(results.last() is ParseResult.Failure)
    }


    @Test
    fun `cleanTitle removes project gutenberg prefixes`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("cleanTitle", String::class.java)
        method.isAccessible = true
        val result = method.invoke(parser, "The Project Gutenberg eBook of A Christmas Carol, by Charles Dickens.") as String
        assertFalse(result.contains("Project Gutenberg"))
    }


    @Test
    fun `escape handles special characters`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("escape", String::class.java)
        method.isAccessible = true

        val result = method.invoke(parser, "<script>") as String
        assertEquals("&lt;script&gt;", result)
    }


    @Test
    fun `processImagePaths rewrites img src paths`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("processImagePaths", String::class.java)
        method.isAccessible = true

        val html = """<img src="C:/temp/images/pic.jpg">"""
        val result = method.invoke(parser, html) as String
        // Should all be ../extracted/images/imageName.extension
        assertTrue(result.contains("../extracted/images/pic.jpg"))
    }


    @Test
    fun `isLikelyChapterMarker detects valid chapter`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("isLikelyChapterMarker", Element::class.java)
        method.isAccessible = true
        val element = Jsoup.parseBodyFragment("<div class=\"header\">\n" +
                "<h2>CHAPTER I<br>\n" +
                "THE AEROPLANE</h2>\n" +
                "</div>").body().child(0)
        val result = method.invoke(parser, element) as Boolean
        assertTrue(result)
    }

    @Test
    fun `isLikelyChapterMarker rejects short text`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("isLikelyChapterMarker", Element::class.java)
        method.isAccessible = true
        val element = Jsoup.parseBodyFragment("<div>Hi</div>").body().child(0)
        val result = method.invoke(parser, element) as Boolean
        assertFalse(result)
    }


    @Test
    fun `extractChapterTitle strips chapter prefix and numerals`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("extractChapterTitle", Element::class.java)
        method.isAccessible = true
        val element = Jsoup.parseBodyFragment("<h2>CHAPTER II - The Adventure</h2>").body().child(0)
        val result = method.invoke(parser, element) as String
        assertEquals("The Adventure", result)
    }

    @Test
    fun `extractChapterContentFromMarker returns chapter HTML`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod(
            "extractChapterContentFromMarker", Element::class.java, Int::class.javaPrimitiveType, List::class.java
        )
        method.isAccessible = true

        val doc = Jsoup.parse("""
            <div class='header'><h2>CHAPTER I</h2></div>
            <p>Some text</p>
            <div class='header'><h2>CHAPTER II</h2></div>
        """.trimIndent())
        val elements = doc.select("div.header").toList()
        val result = method.invoke(parser, elements.first(), 0, elements) as String
        assertTrue(result.contains("Some text"))
    }

    @Test
    fun `writeHtmlFile creates valid html`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("writeHtmlFile", File::class.java, String::class.java)
        method.isAccessible = true
        val target = File(tempDir, "output.html")
        method.invoke(parser, target, "<p>Hello</p>")
        assertTrue(target.readText().contains("<p>Hello</p>"))
    }

    @Test
    fun `findChapterElements identifies chapter divs`() {
        val method = HtmlBookParser::class.java.getDeclaredMethod("findChapterElements", org.jsoup.nodes.Document::class.java)
        method.isAccessible = true
        val doc = Jsoup.parse("""
            <div class="header">
                <h2>CHAPTER I<br>
                THE AEROPLANE</h2>
            </div>
            <div class="header">
                <h2>CHAPTER II<br>
                AEROPLANE DEVELOPMENT</h2>
            </div>
        """.trimIndent())
        val result = method.invoke(parser, doc) as List<*>
        assertEquals(2, result.size)
    }
}

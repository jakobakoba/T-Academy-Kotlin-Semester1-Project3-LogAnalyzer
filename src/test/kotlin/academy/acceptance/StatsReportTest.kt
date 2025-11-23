package academy.acceptance

import academy.Application
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import picocli.CommandLine

class StatsReportTest {
    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    fun jsonTest() {
        val outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile1.log",
            "-f",
            "json",
            "-o",
            outputFile,
        )
        assertEquals(0, exitCode)
        assertTrue(File(outputFile).exists())

        val content = File(outputFile).readText()
        assertTrue(content.isNotEmpty())
        assertTrue(content.startsWith("{"))
        assertTrue(content.endsWith("}"))
        assertTrue(content.contains("\"totalRequestsCount\""))

        File(outputFile).delete()
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    fun markdownTest() {
        val outputFile = "results.md"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile1.log",
            "-f",
            "markdown",
            "-o",
            outputFile,
        )
        assertEquals(0, exitCode)
        assertTrue(File(outputFile).exists())

        val content = File(outputFile).readText()
        assertTrue(content.isNotEmpty())
        assertTrue(content.contains("#### Общая информация"))
        assertTrue(content.contains("#### Запрашиваемые ресурсы"))
        assertTrue(content.contains("95p размера ответа "))

        File(outputFile).delete()
    }

//    @Test
//    @DisplayName("Сохранение статистики в формате ADOC")
//    fun adocTest() { fail<Any>("Not implemented yet") }
}

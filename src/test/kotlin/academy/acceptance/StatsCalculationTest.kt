package academy.acceptance

import academy.Application
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import picocli.CommandLine

class StatsCalculationTest {
    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    fun statsCalculationTest() {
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
        assertTrue(content.contains("\"totalRequestsCount\""))
        assertTrue(content.contains("\"responseSizeInBytes\""))
        assertTrue(content.contains("\"resources\""))
        assertTrue(content.contains("\"responseCodes\""))

        File(outputFile).delete()
    }
}

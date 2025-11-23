package academy

import java.io.File
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import picocli.CommandLine

class ApplicationTest {
    @Test
    @DisplayName("Базовая проверка работоспособности программы")
    fun happyPathTest() {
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
        File(outputFile).delete()
    }
}

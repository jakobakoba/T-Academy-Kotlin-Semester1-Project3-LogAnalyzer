package academy.acceptance

import academy.Application
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import picocli.CommandLine

class LogFileParsingTest {
    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    fun localFileProcessingTest() {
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

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    fun remoteFileProcessingTest() {
        val outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "https://gist.githubusercontent.com/jakobakoba/cb4591ebb8a180a9bb899314a4d4351d/" +
                "raw/d0e1430eda845e8e65d6c327483ccd361697e229/tacademynginx.log",
            "-f",
            "json",
            "-o",
            outputFile,
        )
        assertEquals(0, exitCode)
        assertTrue(File(outputFile).exists())
        File(outputFile).delete()
    }

    @Test
    @DisplayName(
        (
            "На вход передан валидный локальный log-файл, " +
                "часть строк в котором нужно отфильтровать по --from и --to"
            ),
    )
    fun localFileProcessingAndFilteringTest() {
        val outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p", "testfile1.log",
            "-f", "json",
            "-o", outputFile,
            "--from", "2015-05-17",
            "--to", "2015-05-17",
        )
        assertEquals(0, exitCode)
        assertTrue(File(outputFile).exists())
        File(outputFile).delete()
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    fun damagedLocalFileProcessingTest() {
        val outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile2broken.log",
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

package academy.acceptance

import academy.Application
import java.io.File
import java.util.stream.Stream
import kotlin.test.assertEquals
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.NullAndEmptySource
import org.junit.jupiter.params.provider.ValueSource
import picocli.CommandLine

class ArgumentValidationTest {
    private var outputFile: String? = null

    @AfterEach
    fun cleanup() {
        outputFile?.let { File(it).delete() }
        outputFile = null
    }

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    fun test1() {
        outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile.txt",
            "-f",
            "json",
            "-o",
            outputFile,
        )
        assertEquals(2, exitCode)
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    fun test2() {
        outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "https://raw.githubusercontent.com/elastic/testexample1.log",
            "-f",
            "json",
            "-o",
            outputFile,
        )
        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @ValueSource(strings = [".docx"])
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    fun test3(extension: String) {
        outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile$extension",
            "-f",
            "json",
            "-o",
            outputFile,
        )
        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = ["2025.01.01 10:30", "today"])
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    fun test4(from: String?) {
        outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile.log",
            "-f",
            "json",
            "-o",
            outputFile,
            "--from",
            from ?: "",
        )
        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @ValueSource(strings = ["txt"])
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    fun test5(format: String) {
        outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile.log",
            "-f",
            format,
            "-o",
            outputFile,
        )
        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    fun test6(format: String, output: String?) {
        outputFile = output
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile.log",
            "-f",
            format,
            "-o",
            outputFile,
        )
        assertEquals(2, exitCode)
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    fun test7() {
        outputFile = "results.json"
        File(outputFile).createNewFile()
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile.log",
            "-f",
            "json",
            "-o",
            outputFile,
        )
        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @ValueSource(strings = ["--path", "--output", "--format", "-p", "-o", "-f"])
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    fun test8(argument: String) {
        outputFile = "results.json"
        val args = when (argument) {
            "--path", "-p" -> arrayOf("-f", "json", "-o", outputFile ?: "")
            "--format", "-f" -> arrayOf("-p", "testfile.log", "-o", outputFile ?: "")
            "--output", "-o" -> arrayOf("-p", "testfile.log", "-f", "json")
            else -> arrayOf()
        }
        val exitCode = CommandLine(Application()).execute(*args)
        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @ValueSource(strings = ["--input", "--filter"])
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    fun test9(argument: String) {
        outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p",
            "testfile.log",
            "-f",
            "json",
            "-o",
            outputFile,
            argument,
            "fortest",
        )
        assertEquals(2, exitCode)
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    fun test10() {
        outputFile = "results.json"
        val exitCode = CommandLine(Application()).execute(
            "-p", "testfile.log",
            "-f", "json",
            "-o", outputFile,
            "--from", "2025-03-01",
            "--to", "2025-02-01",
        )
        assertEquals(2, exitCode)
    }

    private companion object {
        @JvmStatic
        fun test6ArgumentsSource(): Stream<Arguments> {
            return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"),
            )
        }
    }
}

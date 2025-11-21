package academy.acceptance

import academy.Application
import java.util.stream.Stream
import kotlin.test.assertEquals
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.NullAndEmptySource
import org.junit.jupiter.params.provider.ValueSource
import picocli.CommandLine

class ArgumentValidationTest {
    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    fun test1() {
        val exitCode = CommandLine(Application()).execute(
            "-p", "testfile.txt",
            "-f", "json",
            "-o", "results.json"
        )

        assertEquals(2, exitCode)
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    fun test2() {
        val exitCode = CommandLine(Application()).execute(
            "-p", "http://github.com/testfile.log",
            "-f", "json",
            "-o", "results.json"
        )

        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @ValueSource(strings = [".docx"])
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    fun test3(extension: String) {
        val exitCode = CommandLine(Application()).execute(
            "-p", "testfile$extension",
            "-f", "json",
            "-o", "results.json"
        )

        assertEquals(2, exitCode)
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = ["2025.01.01 10:30", "today"])
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    fun test4(from: String) {
        fail<Any>("Not implemented yet")
    }

    @ParameterizedTest
    @ValueSource(strings = ["txt"])
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    fun test5(format: String) {
        fail<Any>("Not implemented yet")
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    fun test6(format: String, output: String?) {
        fail<Any>("Not implemented yet")
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    fun test7() {
        fail<Any>("Not implemented yet")
    }

    @ParameterizedTest
    @ValueSource(strings = ["--path", "--output", "--format", "-p", "-o", "-f"])
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    fun test8(argument: String) {
        fail<Any>("Not implemented yet")
    }

    @ParameterizedTest
    @ValueSource(strings = ["--input", "--filter"])
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    fun test9(argument: String) {
        fail<Any>("Not implemented yet")
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    fun test10() {
        fail<Any?>("Not implemented yet")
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

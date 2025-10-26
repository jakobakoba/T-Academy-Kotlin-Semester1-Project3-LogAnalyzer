package academy.acceptance

import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class LogFileParsingTest {
    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    fun localFileProcessingTest() { fail<Any>("Not implemented yet") }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    fun remoteFileProcessingTest() { fail<Any>("Not implemented yet") }

    @Test
    @DisplayName(
        (
            "На вход передан валидный локальный log-файл, " +
                "часть строк в котором нужно отфильтровать по --from и --to"
            ),
    )
    fun localFileProcessingAndFilteringTest() { fail<Any>("Not implemented yet") }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    fun damagedLocalFileProcessingTest() { fail<Any>("Not implemented yet") }
}

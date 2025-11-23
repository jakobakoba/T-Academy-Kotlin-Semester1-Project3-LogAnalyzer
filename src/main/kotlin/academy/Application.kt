package academy

import academy.format.formatAsJson
import academy.format.formatAsMarkdown
import java.io.File
import java.io.FileNotFoundException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.Callable
import kotlin.system.exitProcess
import picocli.CommandLine
import picocli.CommandLine.Command

@Command(
    name = "log-analyzer",
    description = ["Command-line utility program that analyzes NGINX logs"],
    version = ["1.0"],
    mixinStandardHelpOptions = true,
)
class Application : Callable<Int> {
    @CommandLine.Option(names = ["--path", "-p"], required = true, arity = "1..*")
    private var path: List<String> = mutableListOf()

    @CommandLine.Option(names = ["--format", "-f"], required = true)
    private var format = "json"

    @CommandLine.Option(names = ["--output", "-o"], required = true)
    private var output = ""

    @CommandLine.Option(names = ["--from"], required = false)
    private var from: String? = null

    @CommandLine.Option(names = ["--to"], required = false)
    private var to: String? = null

    override fun call(): Int {
        try {
            when (format) {
                "json" -> {
                    if (!output.endsWith(".json")) {
                        throw IllegalArgumentException("Формат файла должен иметь расширение .json")
                    }
                }

                "markdown" -> {
                    if (!output.endsWith(".md")) {
                        throw IllegalArgumentException("Формат файла должен иметь расширение .md")
                    }
                }
            }
            val outputFile = File(output)
            if (outputFile.exists()) {
                throw IllegalArgumentException("Выходной файл уже существует")
            }

            val parentDir = outputFile.parentFile ?: File(".")
            if (!parentDir.canWrite()) {
                throw IllegalArgumentException("Директория недоступна для записи")
            }

            var fromDate: LocalDate? = null
            var toDate: LocalDate? = null

            if (from != null) {
                try {
                    fromDate = LocalDate.parse(from, DateTimeFormatter.ISO_LOCAL_DATE)
                } catch (_: Exception) {
                    throw IllegalArgumentException("Неверный формат даты --from")
                }
            }
            if (to != null) {
                try {
                    toDate = LocalDate.parse(to, DateTimeFormatter.ISO_LOCAL_DATE)
                } catch (_: Exception) {
                    throw IllegalArgumentException("Неверный формат даты --to")
                }
            }
            if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
                throw IllegalArgumentException("Дата --from больше чем --to")
            }

            val logEntries = processFiles(path)
            val filteredLogEntries = if (fromDate != null || toDate != null) {
                logEntries.filter { entry ->
                    val entryDate = parseNginxDate(entry.timeLocal).toLocalDate()
                    var include = true

                    if (fromDate != null) {
                        include = include && !entryDate.isBefore(fromDate)
                    }

                    if (toDate != null) {
                        include = include && !entryDate.isAfter(toDate)
                    }
                    include
                }
            } else {
                logEntries
            }
            val formattedResults = when (format) {
                "json" -> formatAsJson(filteredLogEntries)
                "markdown" -> formatAsMarkdown(filteredLogEntries, fromDate, toDate)
                else -> throw IllegalArgumentException("Ожидаются форматы json или markdown")
            }
            writeResultsToFile(formattedResults, output)
            return 0
        } catch (e: IllegalArgumentException) {
            println("Ошибка параметров: ${e.message}")
            return 2
        } catch (e: FileNotFoundException) {
            println("Файл не найден: ${e.message}")
            return 2
        } catch (e: Exception) {
            println("Непредвиденная ошибка: ${e.message}")
            return 1
        }
    }
}

fun main(args: Array<String>) {
    exitProcess(CommandLine(Application()).execute(*args))
}

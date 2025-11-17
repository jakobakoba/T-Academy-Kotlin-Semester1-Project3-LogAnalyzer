package academy

import java.io.FileNotFoundException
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
                        throw IllegalArgumentException("Для формата json файл должен иметь расширение .json")
                    }
                }

                "markdown" -> {
                    if (!output.endsWith(".md")) {
                        throw IllegalArgumentException("Для формата markdown файл долежн иметь расширение .md")
                    }
                }

                else -> throw IllegalArgumentException("Ожидаются форматы json или markdown")
            }

            val logEntries = processFiles(path)
            logEntries.take(20).forEach { entry ->
                println(entry)
            }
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

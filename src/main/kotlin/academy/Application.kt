package academy

import kotlin.system.exitProcess
import picocli.CommandLine
import picocli.CommandLine.Command

@Command(
    name = "log-analyzer",
    description = ["Command-line utility program that analyzes NGINX logs"],
    version = ["1.0"],
    mixinStandardHelpOptions = true,
)
class Application : Runnable {
    @CommandLine.Option(names = ["--path", "-p"], required = true, arity = "1..*")
    private var path: List<String> = mutableListOf()

    @CommandLine.Option(names = ["--format", "-f"], required = false)
    private var format = "json"

    @CommandLine.Option(names = ["--output", "-o"], required = true)
    private var output = ""

    @CommandLine.Option(names = ["--from"], required = false)
    private var from: String? = null

    @CommandLine.Option(names = ["--to"], required = false)
    private var to: String? = null

    override fun run() {
        // реализуйте логику по парсингу лог-файлов
    }
}

fun main(args: Array<String>) {
    val exitCode = CommandLine(Application()).execute(*args)
    exitProcess(exitCode)
}

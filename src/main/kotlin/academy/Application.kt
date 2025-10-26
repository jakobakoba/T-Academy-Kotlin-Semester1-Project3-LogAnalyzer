package academy

import kotlin.system.exitProcess
import picocli.CommandLine
import picocli.CommandLine.Command

@Command(
    name = "academy.Application Example",
    version = ["Example 1.0"],
    mixinStandardHelpOptions = true,
)
class Application : Runnable {
    override fun run() {
        // реализуйте логику по парсингу лог-файлов
    }
}

fun main(args: Array<String>) {
    val exitCode = CommandLine(Application()).execute(*args)
    exitProcess(exitCode)
}

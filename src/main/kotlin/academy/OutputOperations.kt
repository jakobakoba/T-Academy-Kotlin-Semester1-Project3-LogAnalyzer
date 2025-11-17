package academy

import java.io.File

fun formatAsJson(logEntries: List<LogEntry>): String {
    return """
        totalRequestsCount: ${logEntries.size}
    """.trimIndent()
}

fun formatAsMarkdown(logEntries: List<LogEntry>): String {
    return """
        #### Общая информация

    """.trimIndent()
}

fun writeResultsToFile(results: String, output: String) {
    try {
        File(output).writeText(results)
    } catch (_: Exception) {
        throw RuntimeException("Ошибка записи в файл")
    }
}

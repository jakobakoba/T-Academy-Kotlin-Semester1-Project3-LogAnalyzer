package academy

import java.io.File

data class ResponseSizeStats (
    val average: Double,
    val max: Double,
    val p95: Double
)

data class ResouceCount(
    val resource: String,
    val count: Int
)

data class ResponseCodeCount (
    val code: Int,
    val count: Int
)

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

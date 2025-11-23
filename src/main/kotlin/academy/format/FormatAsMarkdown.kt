package academy.format

import academy.LogEntry
import academy.getStatusCodeName
import academy.stats.calculateResponseSizeStats
import academy.stats.getResponseCodeCounts
import academy.stats.getTopResources
import java.text.DecimalFormat
import java.time.LocalDate

fun formatAsMarkdown(logEntries: List<LogEntry>, fromDate: LocalDate? = null, toDate: LocalDate? = null): String {
    val files = logEntries.mapNotNull { it.fileName }.distinct()
    val totalRequestCount = logEntries.size
    val responseSizeStats = calculateResponseSizeStats(logEntries)
    val responseCodes = getResponseCodeCounts(logEntries).sortedByDescending { it.count }
    val resources = getTopResources(logEntries)

    val df = DecimalFormat("0.##")

    return buildString {
        append("#### Общая информация\n")
        append("\n")
        append("|        Метрика        |     Значение |\n")
        append("|:---------------------:|-------------:|\n")
        append("|       Файл(-ы)        | `${files.joinToString(", ")}` |\n")
        append("|    Начальная дата     |  ${fromDate?.toString() ?: "-"} |\n")
        append("|     Конечная дата     |  ${toDate?.toString() ?: "-"} |\n")
        append("|  Количество запросов  |       $totalRequestCount |\n")
        append("| Средний размер ответа |         ${df.format(responseSizeStats.average)}b |\n")
        append("|  95p размера ответа   |         ${df.format(responseSizeStats.p95)}b |\n")

        append("\n")
        append("#### Запрашиваемые ресурсы\n")
        append("\n")

        append("|     Ресурс      | Количество |\n")
        append("|:---------------:|-----------:|\n")
        resources.forEach { (resource, count) ->
            append("|  $resource  |     $count |\n")
        }
        append("\n")
        append("#### Коды ответа\n")
        append("\n")
        append("| Код |          Имя          | Количество |\n")
        append("|:---:|:---------------------:|-----------:|\n")
        responseCodes.forEach { (code, count) ->
            append("| $code |          ${getStatusCodeName(code)}           |       $count |\n")
        }
    }
}

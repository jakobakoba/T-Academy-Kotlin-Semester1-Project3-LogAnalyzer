package academy

import java.io.File
import java.text.DecimalFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.round

data class ResponseSizeStats(
    val average: Double,
    val max: Double,
    val p95: Double
)

data class ResourceCount(
    val resource: String,
    val count: Int
)

data class ResponseCodeCount(
    val code: Int,
    val count: Int
)

data class DailyRequestStat(
    val date: String,
    val weekday: String,
    val count: Int,
    val percentage: Double
)

fun extractResource(request: String): String {
    val regex = """[A-Z]+\s+(.*?)\s+.*""".toRegex()
    val matchResult = regex.find(request)
    return matchResult?.groupValues?.get(1) ?: request
}

fun calculateResponseSizeStats(logEntries: List<LogEntry>): ResponseSizeStats {
    val responseSizes = logEntries.map { it.bodyBytesSent.toDouble() }
    if (responseSizes.isEmpty()) {
        return ResponseSizeStats(0.0, 0.0, 0.0)
    }
    val averageSize = responseSizes.average()
    val maxSize = responseSizes.maxOrNull() ?: 0.0

    val p95 = if (responseSizes.isNotEmpty()) {
        val sorted = responseSizes.sorted()
        val n = sorted.size
        val x = 0.95 * (n - 1) + 1
        when {
            x <= 1 -> sorted[0]
            x >= n -> sorted[n - 1]
            else -> {
                val floorIndex = kotlin.math.floor(x).toInt() - 1
                val fractionalPart = x % 1
                sorted[floorIndex] + fractionalPart * (sorted[floorIndex + 1] - sorted[floorIndex])
            }
        }
    } else 0.0
    return ResponseSizeStats(averageSize, maxSize, p95)
}

fun getTopResources(logEntries: List<LogEntry>): List<ResourceCount> {
    return logEntries.map { entry ->
        extractResource(entry.request)
    }.groupingBy { it }.eachCount()
        .toList()
        .sortedByDescending { it.second }
        .take(10)
        .map { ResourceCount(it.first, it.second) }
}

fun getResponseCodeCounts(logEntries: List<LogEntry>): List<ResponseCodeCount> {
    return logEntries.groupingBy { it.status }.eachCount()
        .toList()
        .map { ResponseCodeCount(it.first, it.second) }
}

fun calculatePerDate(logEntries: List<LogEntry>): List<DailyRequestStat> {
    if (logEntries.isEmpty()) return emptyList()
    val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val totalRequests = logEntries.size.toDouble()

    val validEntries = logEntries.filter { entry ->
        try {
            parseNginxDate(entry.timeLocal)
            true
        } catch (_: Exception) {
            false
        }
    }

    val dateCounts = validEntries.groupingBy { entry ->
        parseNginxDate(entry.timeLocal).toLocalDate()
    }.eachCount()

    return dateCounts.map { (date, count) ->
        val formattedDate = date.format(outputFormatter)
        val weekday = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "Monday"
            DayOfWeek.TUESDAY -> "Tuesday"
            DayOfWeek.WEDNESDAY -> "Wednesday"
            DayOfWeek.THURSDAY -> "Thursday"
            DayOfWeek.FRIDAY -> "Friday"
            DayOfWeek.SATURDAY -> "Saturday"
            DayOfWeek.SUNDAY -> "Sunday"
        }
        val percentage = round(count.toDouble() / totalRequests * 100 * 100) / 100.0

        DailyRequestStat(formattedDate, weekday, count, percentage)
    }.sortedBy { it.date }
}

fun formatAsJson(logEntries: List<LogEntry>): String {
    val files = logEntries.mapNotNull { it.fileName }
        .map { fileName ->
            File(fileName).name
        }
        .distinct()
    val totalRequestCount = logEntries.size
    val responseSizeStats = calculateResponseSizeStats(logEntries)
    val resources = getTopResources(logEntries)
    val responseCodes = getResponseCodeCounts(logEntries)
    val requestsPerDate = calculatePerDate(logEntries)

    val uniqueProtocols = logEntries.map { entry ->
        val match = """.*?(HTTP/\d\.\d|grpc).*""".toRegex().find(entry.request)
        match?.groupValues?.get(1) ?: "Unknown"
    }.distinct()

    val dfWithDecimal = DecimalFormat("0.0#")
    val dfPercentage = DecimalFormat("0.##")

    return buildString {
        append("{\n")
        append("    \"files\": [\n")
        append(files.joinToString(",\n") { "        \"$it\"" })
        append("\n    ],\n")
        append("    \"totalRequestsCount\": $totalRequestCount,\n")
        append("    \"responseSizeInBytes\": {\n")
        append("        \"average\": ${dfWithDecimal.format(responseSizeStats.average)},\n")
        append("        \"max\": ${dfWithDecimal.format(responseSizeStats.max)},\n")
        append("        \"p95\": ${dfWithDecimal.format(responseSizeStats.p95)}\n")
        append("    },\n")
        append("    \"resources\": [\n")
        append(resources.joinToString(",\n") { resource ->
            "        {\n" +
                "            \"resource\": \"${resource.resource}\",\n" +
                "            \"totalRequestsCount\": ${resource.count}\n" +
                "        }"
        })
        append("\n    ],\n")
        append("    \"responseCodes\": [\n")
        append(responseCodes.joinToString(",\n") { code ->
            "        {\n" +
                "            \"code\": ${code.code},\n" +
                "            \"totalResponsesCount\": ${code.count}\n" +
                "        }"
        })
        append("\n    ],\n")
        append("    \"requestsPerDate\": [\n")
        append(requestsPerDate.joinToString(",\n") { stat ->
            "        {\n" +
                "            \"date\": \"${stat.date}\",\n" +
                "            \"weekday\": \"${stat.weekday}\",\n" +
                "            \"totalRequestsCount\": ${stat.count},\n" +
                "            \"totalRequestsPercentage\": ${dfPercentage.format(stat.percentage)}\n" +
                "        }"
        })
        append("\n    ],\n")
        append("    \"uniqueProtocols\": [\n")
        append(uniqueProtocols.joinToString(",\n") { "        \"$it\"" })
        append("\n    ]\n")
        append("}")
    }
}

fun getStatusCodeName(code: Int): String {
    return when (code) {
        200 -> "OK"
        201 -> "Created"
        204 -> "No Content"
        301 -> "Moved Permanently"
        400 -> "Bad Request"
        401 -> "Unauthorized"
        403 -> "Forbidden"
        404 -> "Not Found"
        500 -> "Internal Server Error"
        503 -> "Service Unavailable"
        in 100..199 -> "Informational"
        in 200..299 -> "Success"
        in 300..399 -> "Redirection"
        in 400..499 -> "Client Error"
        in 500..599 -> "Server Error"
        else -> "Unknown"
    }
}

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

fun writeResultsToFile(results: String, output: String) {
    try {
        File(output).writeText(results)
    } catch (_: Exception) {
        throw RuntimeException("Ошибка записи в файл")
    }
}

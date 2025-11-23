package academy.stats

import academy.DailyRequestStat
import academy.LogEntry
import academy.ResourceCount
import academy.ResponseCodeCount
import academy.ResponseSizeStats
import academy.extractResource
import academy.parseNginxDate
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import kotlin.math.round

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
    } else {
        0.0
    }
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

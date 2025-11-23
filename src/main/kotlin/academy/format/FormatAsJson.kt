package academy.format

import academy.LogEntry
import academy.stats.calculatePerDate
import academy.stats.calculateResponseSizeStats
import academy.stats.getResponseCodeCounts
import academy.stats.getTopResources
import java.io.File
import java.text.DecimalFormat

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
        append(
            resources.joinToString(",\n") { resource ->
                "        {\n" +
                    "            \"resource\": \"${resource.resource}\",\n" +
                    "            \"totalRequestsCount\": ${resource.count}\n" +
                    "        }"
            },
        )
        append("\n    ],\n")
        append("    \"responseCodes\": [\n")
        append(
            responseCodes.joinToString(",\n") { code ->
                "        {\n" +
                    "            \"code\": ${code.code},\n" +
                    "            \"totalResponsesCount\": ${code.count}\n" +
                    "        }"
            },
        )
        append("\n    ],\n")
        append("    \"requestsPerDate\": [\n")
        append(
            requestsPerDate.joinToString(",\n") { stat ->
                "        {\n" +
                    "            \"date\": \"${stat.date}\",\n" +
                    "            \"weekday\": \"${stat.weekday}\",\n" +
                    "            \"totalRequestsCount\": ${stat.count},\n" +
                    "            \"totalRequestsPercentage\": ${dfPercentage.format(stat.percentage)}\n" +
                    "        }"
            },
        )
        append("\n    ],\n")
        append("    \"uniqueProtocols\": [\n")
        append(uniqueProtocols.joinToString(",\n") { "        \"$it\"" })
        append("\n    ]\n")
        append("}")
    }
}

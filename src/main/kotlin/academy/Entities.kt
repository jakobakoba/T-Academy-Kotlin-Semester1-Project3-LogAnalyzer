package academy

data class LogEntry(
    val remoteAddr: String,
    val remoteUser: String,
    val timeLocal: String,
    val request: String,
    val status: Int,
    val bodyBytesSent: Int,
    val httpReferer: String,
    val httpUserAgent: String,
    val fileName: String? = null,
)

data class ResponseSizeStats(
    val average: Double,
    val max: Double,
    val p95: Double,
)

data class ResourceCount(
    val resource: String,
    val count: Int,
)

data class ResponseCodeCount(
    val code: Int,
    val count: Int,
)

data class DailyRequestStat(
    val date: String,
    val weekday: String,
    val count: Int,
    val percentage: Double,
)

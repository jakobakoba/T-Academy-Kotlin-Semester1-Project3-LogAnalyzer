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
    val fileName: String? = null
)

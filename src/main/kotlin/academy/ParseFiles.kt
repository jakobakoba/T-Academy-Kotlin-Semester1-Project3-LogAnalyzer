package academy

import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

private val logger: Logger = LogManager.getLogger("academy.ParseFilesKt")
fun parseLine(line: String, fileName: String? = null): LogEntry? {
    val regex = """^(\S+) - (\S+) \[(.+?)\] "(.+?)" (\d+) (\d+) "(.*?)" "(.*?)"$""".toRegex()
    val matchResult = regex.find(line)

    return if (matchResult != null) {
        val (remoteAddr, remoteUser, timeLocal, request, status, bodyBytesSent, httpReferer, httpUserAgent) = matchResult.destructured
        LogEntry(
            remoteAddr,
            remoteUser,
            timeLocal,
            request,
            status.toInt(),
            bodyBytesSent.toInt(),
            httpReferer,
            httpUserAgent,
            fileName
        )
    } else {
        logger.warn("Неправильный формат строки: $line")
        null
    }
}

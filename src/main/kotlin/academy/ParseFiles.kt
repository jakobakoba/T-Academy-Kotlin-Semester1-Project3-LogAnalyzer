package academy

import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

private val logger: Logger = LogManager.getLogger("academy.ParseFilesKt")

fun parseLine(line: String, fileName: String? = null): LogEntry? {
    val regex = """^(\S+) - (\S+) \[(.+?)\] "(.+?)" (\d+) (\d+) "(.*?)" "(.*?)"$""".toRegex()
    val matchResult = regex.find(line)

    return if (matchResult != null) {
        val (
            remoteAddr, remoteUser, timeLocal, request, status, bodyBytesSent,
            httpReferer, httpUserAgent,
        ) = matchResult.destructured

        try {
            parseNginxDate(timeLocal)
        } catch (_: Exception) {
            logger.warn("Неправильный формат даты: $line")
            return null
        }

        if (!status.matches(Regex("""^\d{3}$"""))) {
            logger.warn("Неправильный формат статуса: $line")
            return null
        }

        if (!bodyBytesSent.matches(Regex("""^\d+$"""))) {
            logger.warn("Неправильный формат размера ответа:$line")
            return null
        }
        if (!request.matches(Regex("""^[A-Z]+ .*"""))) {
            logger.warn("Отсутствует HTTP метод в запросе: $line")
            return null
        }

        if (!request.contains("HTTP/") && !request.contains("grpc")) {
            logger.warn("Отсуствует протокол в запросе: $line")
            return null
        }

        LogEntry(
            remoteAddr,
            remoteUser,
            timeLocal,
            request,
            status.toInt(),
            bodyBytesSent.toInt(),
            httpReferer,
            httpUserAgent,
            fileName,
        )
    } else {
        logger.warn("Неправильный формат строки: $line")
        null
    }
}

fun parseNginxDate(nginxDate: String): LocalDateTime {
    val formatter = DateTimeFormatter.ofPattern("d/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH)
    val zonedDateTime = ZonedDateTime.parse(nginxDate, formatter)
    return zonedDateTime.toLocalDateTime()
}

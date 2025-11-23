package academy

import java.io.File

fun extractResource(request: String): String {
    val regex = """[A-Z]+\s+(.*?)\s+.*""".toRegex()
    val matchResult = regex.find(request)
    return matchResult?.groupValues?.get(1) ?: request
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

fun writeResultsToFile(results: String, output: String) {
    try {
        File(output).writeText(results)
    } catch (_: Exception) {
        throw RuntimeException("Ошибка записи в файл")
    }
}

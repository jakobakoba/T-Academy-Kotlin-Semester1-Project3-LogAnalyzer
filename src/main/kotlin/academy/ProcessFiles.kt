package academy

import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.Paths

fun processFiles(path: List<String>): List<LogEntry> {
    val list = mutableListOf<LogEntry>()
    for (file in path) {
        val logEntries = if (file.startsWith("http")) {
            processRemoteFile(file)
        } else {
            processLocalFiles(file)
        }
        list.addAll(logEntries)
    }
    return list
}

fun processLocalFiles(filePath: String): List<LogEntry> {
    val logEntries = mutableListOf<LogEntry>()
    if (filePath.contains("*") || filePath.contains("?")) {
        processFilePattern(filePath, logEntries)
    } else {
        logEntries.addAll(processSingleLocalFile(filePath))
    }
    return logEntries
}

fun processFilePattern(pattern: String, logEntries: MutableList<LogEntry>) {
    try {
        val path = Paths.get(pattern)
        val parentDir = path.parent ?: Paths.get(".")
        val fileNamePattern = path.fileName?.toString() ?: "*"

        if (Files.exists(parentDir) && Files.isDirectory(parentDir)) {
            Files.newDirectoryStream(parentDir, fileNamePattern).use { stream ->
                stream.forEach { file ->
                    val fileName = file.toString()
                    if (fileName.endsWith(".txt") || fileName.endsWith(".log")) {
                        try {
                            logEntries.addAll(processSingleLocalFile(file.toString()))
                        } catch (e: Exception) {
                            throw RuntimeException("Ошибка обработки файла ${file}: ${e.message}")
                        }
                    }
                }
            }
            if (logEntries.isEmpty()) {
                throw FileNotFoundException("Нет найдено файлов с поддерживаемым форматом")
            }
        } else {
            throw FileNotFoundException("Директория не существует")
        }
    } catch (e: Exception) {
        throw RuntimeException("Ошибка обработки шаблона $pattern: ${e.message}")
    }
}

fun processRemoteFile(url: String): List<LogEntry> {
    try {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 3600000

        when (connection.responseCode) {
            in 400..499 -> throw FileNotFoundException("Удаленный файл не найден")
            in 500..599 -> throw IllegalArgumentException("Ошибка сервера")
        }

        val logEntries = mutableListOf<LogEntry>()

        connection.getInputStream().bufferedReader().use { reader ->
            var line: String? = reader.readLine()
            while (line != null) {
                val logEntry = parseLine(line, url)
                if (logEntry != null) {
                    logEntries.add(logEntry)
                }
                line = reader.readLine()
            }
        }
        return logEntries
    } catch (e: IOException) {
        throw FileNotFoundException("Ошибка сетевого соединения при загрузке $url: ${e.message}")
    } catch (e: Exception) {
        throw RuntimeException("Ошибка обработки удаленного файла $url: ${e.message}")
    }
}

fun processSingleLocalFile(file: String): List<LogEntry> {
    val fileObj = File(file)
    if (!fileObj.exists()) {
        throw FileNotFoundException(file)
    }
    if (!file.endsWith(".txt") && !file.endsWith(".log")) {
        throw IllegalArgumentException("неподдерживаемый формат файла $file")
    }
    val logEntries = mutableListOf<LogEntry>()

    Files.newBufferedReader(Paths.get(file)).use { reader ->
        var line: String? = reader.readLine()
        while (line != null) {
            val logEntry = parseLine(line, file)
            if (logEntry != null) {
                logEntries.add(logEntry)
            }
            line = reader.readLine()
        }
    }
    return logEntries
}

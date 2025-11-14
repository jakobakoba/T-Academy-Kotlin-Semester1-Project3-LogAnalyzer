package academy

import java.io.File
import java.io.FileNotFoundException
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
                            println("Ошибка обработки файла ${file}: ${e.message}")
                        }
                    }
                }
            }
        }
    } catch (e: Exception) {
        throw RuntimeException("Ошибка обработки шаблона $pattern: ${e.message}")
    }
}

fun processRemoteFile(file: String): List<LogEntry> {
    return emptyList()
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
            val logEntry = parseLine(line)
            if (logEntry != null) {
                logEntries.add(logEntry)
            }
            line = reader.readLine()
        }
    }
    return logEntries
}

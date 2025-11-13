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
            processLocalFile(file)
        }
        list.addAll(logEntries)
    }
    return list
}

fun processRemoteFile(file: String): List<LogEntry> {
    return emptyList()
}

fun processLocalFile(file: String): List<LogEntry> {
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
            if (logEntry != null){
                logEntries.add(logEntry)
            }
            line = reader.readLine()
        }
    }
    return logEntries
}

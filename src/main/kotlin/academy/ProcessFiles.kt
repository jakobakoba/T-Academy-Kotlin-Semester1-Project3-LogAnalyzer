package academy

fun processFiles(path: List<String>): List<LogEntry> {
    val list = mutableListOf<LogEntry>()

    for (file in path){
        val logEntries = if (file.startsWith("http")){
            processRemoteFile(file)
        } else {
            processLocalFile(file)
        }
        list.addAll(logEntries)
    }
    return list
}

fun processRemoteFile(file: String) : List<LogEntry> {
    return emptyList()
}

fun processLocalFile(file: String): List<LogEntry> {
    return emptyList()
}

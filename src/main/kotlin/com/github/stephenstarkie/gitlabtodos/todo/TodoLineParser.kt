package com.github.stephenstarkie.gitlabtodos.todo

data class TodoLine(
    val indent: String,
    val text: String,
)

object TodoLineParser {
    private val todoPattern = Regex("""^(\s*)//\s*TODO:\s*(.+?)\s*$""")

    fun parse(line: String): TodoLine? {
        val match = todoPattern.matchEntire(line) ?: return null
        return TodoLine(
            indent = match.groupValues[1],
            text = match.groupValues[2],
        )
    }
}

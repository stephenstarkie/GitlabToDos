package com.github.stephenstarkie.gitlabtodos.todo

object GitLabIssueReferenceParser {
    private val issuePattern = Regex("""\bGitLab\s+#(\d+)\b""")

    fun parse(line: String): Long? =
        issuePattern.find(line)?.groupValues?.get(1)?.toLongOrNull()
}

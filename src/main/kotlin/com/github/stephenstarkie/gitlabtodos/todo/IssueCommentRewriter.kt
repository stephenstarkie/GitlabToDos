package com.github.stephenstarkie.gitlabtodos.todo

object IssueCommentRewriter {
    fun replacementFor(todoLine: TodoLine, issueIid: Long): String =
        "${todoLine.indent}// GitLab #$issueIid: ${todoLine.text}"
}

package com.github.stephenstarkie.gitlabtodos.gitlab

object GitLabIssueDescription {
    fun build(linkText: String, sourcePermalink: String, todoText: String): String =
        "[$linkText]($sourcePermalink) - $todoText"
}

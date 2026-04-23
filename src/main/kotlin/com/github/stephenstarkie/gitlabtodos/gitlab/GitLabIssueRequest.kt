package com.github.stephenstarkie.gitlabtodos.gitlab

data class GitLabIssueRequest(
    val title: String,
    val description: String,
    val labels: String,
)

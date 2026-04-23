package com.github.stephenstarkie.gitlabtodos.gitlab

object GitLabProjectUrl {
    fun fromSettings(baseUrl: String, projectIdOrPath: String): String? {
        val normalizedBaseUrl = baseUrl.trim().trimEnd('/')
        val project = projectIdOrPath.trim().trim('/')
        if (normalizedBaseUrl.isBlank() || project.isBlank() || project.all { it.isDigit() }) {
            return null
        }

        return "$normalizedBaseUrl/$project"
    }
}

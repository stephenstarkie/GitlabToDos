package com.github.stephenstarkie.gitlabtodos.gitlab

import com.intellij.openapi.components.Service
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Service(Service.Level.APP)
class GitLabService {
    fun createIssue(baseUrl: String, projectIdOrPath: String, token: String, request: GitLabIssueRequest): Result<GitLabIssue> = runCatching {
        val normalizedBaseUrl = baseUrl.trimEnd('/')
        require(isValidBaseUrl(normalizedBaseUrl)) { "Enter an HTTPS GitLab URL without credentials, query or fragment." }
        val project = projectIdOrPath.trim()
        val encodedProject = URLEncoder.encode(project, StandardCharsets.UTF_8).replace("+", "%20")
        val url = URI("$normalizedBaseUrl/api/v4/projects/$encodedProject/issues").toURL()
        val body = buildJson(request)

        val connection = (url.openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("PRIVATE-TOKEN", token)
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }

        val responseBody = try {
            connection.outputStream.use { it.write(body.toByteArray(StandardCharsets.UTF_8)) }
            check(connection.responseCode in 200..299) { "GitLab returned HTTP ${connection.responseCode}." }
            connection.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
        val iid = parseIssueIid(responseBody)
            ?: error("GitLab response did not include an issue IID.")
        GitLabIssue(iid)
    }

    private fun buildJson(request: GitLabIssueRequest): String {
        val fields = mutableListOf(
            "\"title\":\"${jsonEscape(request.title)}\"",
            "\"description\":\"${jsonEscape(request.description)}\"",
        )

        if (request.labels.isNotBlank()) {
            fields += "\"labels\":\"${jsonEscape(request.labels)}\""
        }

        return "{${fields.joinToString(",")}}"
    }

    private fun parseIssueIid(responseBody: String): Long? =
        Regex(""""iid"\s*:\s*(\d+)""").find(responseBody)?.groupValues?.get(1)?.toLongOrNull()

    private fun jsonEscape(value: String): String = buildString {
        for (char in value) {
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> {
                    if (char.code < 0x20) {
                        append("\\u")
                        append(char.code.toString(16).padStart(4, '0'))
                    } else {
                        append(char)
                    }
                }
            }
        }
    }
}

internal fun isValidBaseUrl(value: String): Boolean = try {
    val uri = URI(value)
    uri.scheme.equals("https", ignoreCase = true) && uri.host != null &&
        uri.userInfo == null && uri.query == null && uri.fragment == null
} catch (_: java.net.URISyntaxException) {
    false
}

package com.github.stephenstarkie.gitlabtodos.git

import java.net.URI

object GitRemoteUrlConverter {
    private val scpLikePattern = Regex("""^(?:.+@)?([^:]+):/?(.+)$""")

    fun toWebProjectUrl(remoteUrl: String, gitLabBaseUrl: String?): String? {
        val trimmed = remoteUrl.trim()
        if (trimmed.isBlank()) {
            return null
        }

        if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) return parseHttpRemote(trimmed)
        parseSshRemote(trimmed, gitLabBaseUrl)?.let { return it }
        return null
    }

    private fun parseHttpRemote(remoteUrl: String): String? = try {
        val uri = URI(remoteUrl)
        if (uri.scheme != "http" && uri.scheme != "https") {
            null
        } else {
            val host = uri.host ?: return null
            val path = stripGitSuffix(uri.rawPath.trim('/'))
            val port = if (uri.port == -1) "" else ":${uri.port}"
            "${uri.scheme}://$host$port/$path"
        }
    } catch (_: Exception) {
        null
    }

    private fun parseSshRemote(remoteUrl: String, gitLabBaseUrl: String?): String? {
        if (remoteUrl.startsWith("ssh://")) {
            return parseSshUri(remoteUrl, gitLabBaseUrl)
        }

        val match = scpLikePattern.matchEntire(remoteUrl) ?: return null
        val host = match.groupValues[1]
        val path = stripGitSuffix(match.groupValues[2].trim('/'))
        return "${baseForHost(host, gitLabBaseUrl)}/$path"
    }

    private fun parseSshUri(remoteUrl: String, gitLabBaseUrl: String?): String? = try {
        val uri = URI(remoteUrl)
        val host = uri.host ?: return null
        val path = stripGitSuffix(uri.path.trim('/'))
        "${baseForHost(host, gitLabBaseUrl)}/$path"
    } catch (_: Exception) {
        null
    }

    private fun baseForHost(host: String, gitLabBaseUrl: String?): String {
        val configured = gitLabBaseUrl?.trimEnd('/')?.takeIf { it.isNotBlank() }
        if (configured != null) {
            return try {
                val uri = URI(configured)
                if (uri.host == host) configured else "https://$host"
            } catch (_: Exception) {
                "https://$host"
            }
        }

        return "https://$host"
    }

    private fun stripGitSuffix(path: String): String =
        path.removeSuffix(".git")
}

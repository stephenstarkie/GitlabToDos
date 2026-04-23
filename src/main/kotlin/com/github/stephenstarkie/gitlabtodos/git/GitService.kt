package com.github.stephenstarkie.gitlabtodos.git

import com.intellij.openapi.components.Service
import com.intellij.openapi.vfs.VirtualFile
import java.io.File
import kotlin.io.path.Path
import kotlin.io.path.relativeTo

@Service(Service.Level.PROJECT)
class GitService {
    fun resolveGitInfo(file: VirtualFile, lineNumber: Int, gitLabProjectUrl: String?): Result<GitInfo> = runCatching {
        val filePath = Path(file.path)
        val workDir = filePath.parent.toFile()
        val rootPath = runGit(workDir, "rev-parse", "--show-toplevel")
        val commitSha = runGit(workDir, "rev-parse", "HEAD")
        val remoteUrl = runGit(workDir, "remote", "get-url", "origin")
        val relativeFilePath = filePath.relativeTo(Path(rootPath)).toString().replace(File.separatorChar, '/')
        val webProjectUrl = gitLabProjectUrl?.takeIf { it.isNotBlank() }
            ?: GitRemoteUrlConverter.toWebProjectUrl(remoteUrl, null)
            ?: error("Could not convert Git remote URL to a GitLab web URL: $remoteUrl")

        GitInfo(
            rootPath = rootPath,
            relativeFilePath = relativeFilePath,
            lineNumber = lineNumber,
            commitSha = commitSha,
            remoteUrl = remoteUrl,
            webProjectUrl = webProjectUrl,
        )
    }

    fun resolveWebProjectUrl(file: VirtualFile, gitLabProjectUrl: String?): Result<String> = runCatching {
        gitLabProjectUrl?.takeIf { it.isNotBlank() }?.let { return@runCatching it }

        val filePath = Path(file.path)
        val workDir = filePath.parent.toFile()
        val remoteUrl = runGit(workDir, "remote", "get-url", "origin")
        GitRemoteUrlConverter.toWebProjectUrl(remoteUrl, null)
            ?: error("Could not convert Git remote URL to a GitLab web URL: $remoteUrl")
    }

    private fun runGit(workDir: File, vararg args: String): String {
        val process = ProcessBuilder(listOf("git") + args)
            .directory(workDir)
            .redirectErrorStream(true)
            .start()

        val output = process.inputStream.bufferedReader().readText().trim()
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            error("git ${args.joinToString(" ")} failed: $output")
        }

        return output
    }
}

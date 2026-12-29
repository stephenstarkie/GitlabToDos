package com.github.stephenstarkie.gitlabtodos.actions

import com.github.stephenstarkie.gitlabtodos.editor.EditorLines
import com.github.stephenstarkie.gitlabtodos.git.GitService
import com.github.stephenstarkie.gitlabtodos.gitlab.GitLabIssueDescription
import com.github.stephenstarkie.gitlabtodos.gitlab.GitLabIssueRequest
import com.github.stephenstarkie.gitlabtodos.gitlab.GitLabProjectUrl
import com.github.stephenstarkie.gitlabtodos.gitlab.GitLabService
import com.github.stephenstarkie.gitlabtodos.gitlab.isValidBaseUrl
import com.github.stephenstarkie.gitlabtodos.settings.AppSettings
import com.github.stephenstarkie.gitlabtodos.settings.SecretStore
import com.github.stephenstarkie.gitlabtodos.todo.IssueCommentRewriter
import com.github.stephenstarkie.gitlabtodos.todo.TodoLineParser
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VirtualFile
import java.nio.file.Path

object CreateGitLabIssueFromTodoHandler {
    fun isAvailable(editor: Editor): Boolean =
        EditorLines.currentLineText(editor)?.let { TodoLineParser.parse(it) } != null

    fun createIssueFromCurrentLine(project: Project, editor: Editor, file: VirtualFile) {
        val document = editor.document
        val lineIndex = EditorLines.currentLineIndex(editor)
        val todoLine = EditorLines.lineText(document, lineIndex)?.let { TodoLineParser.parse(it) }
        if (todoLine == null) {
            showError(project, "Current line is not a supported single-line TODO comment.")
            return
        }

        val settings = service<AppSettings>().state
        val stamp = document.modificationStamp
        ApplicationManager.getApplication().executeOnPooledThread {
            val token = service<SecretStore>().getGitLabToken()
            val validationError = validateSettings(settings.gitLabBaseUrl, settings.projectIdOrPath, token)
            if (validationError != null) {
                showError(project, validationError)
                return@executeOnPooledThread
            }

            createIssueAndRewriteComment(
                project = project,
                file = file,
                document = document,
                stamp = stamp,
                lineIndex = lineIndex,
                todoText = todoLine.text,
                replacement = { issueIid -> IssueCommentRewriter.replacementFor(todoLine, issueIid) },
                gitLabBaseUrl = settings.gitLabBaseUrl,
                projectIdOrPath = settings.projectIdOrPath,
                defaultLabels = settings.defaultLabels,
                token = token!!,
            )
        }
    }

    private fun createIssueAndRewriteComment(
        project: Project,
        file: VirtualFile,
        document: Document,
        stamp: Long,
        lineIndex: Int,
        todoText: String,
        replacement: (Long) -> String,
        gitLabBaseUrl: String,
        projectIdOrPath: String,
        defaultLabels: String,
        token: String,
    ) {
        val gitInfo = project.service<GitService>()
            .resolveGitInfo(
                file = file,
                lineNumber = lineIndex + 1,
                gitLabProjectUrl = GitLabProjectUrl.fromSettings(gitLabBaseUrl, projectIdOrPath),
            )
            .getOrElse {
                showError(project, "Could not resolve git information: ${it.message}")
                return
            }

        val issue = service<GitLabService>()
            .createIssue(
                baseUrl = gitLabBaseUrl,
                projectIdOrPath = projectIdOrPath,
                token = token,
                request = buildIssueRequest(
                    file = file,
                    todoText = todoText,
                    sourcePermalink = gitInfo.sourcePermalink,
                    lineNumber = gitInfo.lineNumber,
                    labels = defaultLabels,
                ),
            )
            .getOrElse {
                showError(project, "Could not create GitLab issue: ${it.message}")
                return
            }

        ApplicationManager.getApplication().invokeLater {
            if (project.isDisposed) return@invokeLater
            if (document.modificationStamp != stamp || !document.isWritable) {
                Messages.showWarningDialog(project,
                    "Created GitLab #${issue.iid}. The file changed or is read-only, so the TODO was left in place.",
                    "GitLab TODOs")
                return@invokeLater
            }
            WriteCommandAction.runWriteCommandAction(project, "Create GitLab Issue from TODO", null, Runnable {
                val startOffset = document.getLineStartOffset(lineIndex)
                val endOffset = document.getLineEndOffset(lineIndex)
                document.replaceString(startOffset, endOffset, replacement(issue.iid))
            })
        }
    }

    private fun buildIssueRequest(
        file: VirtualFile,
        todoText: String,
        sourcePermalink: String,
        lineNumber: Int,
        labels: String,
    ): GitLabIssueRequest {
        val filename = Path.of(file.path).fileName.toString()
        val linkText = "${filename.substringBeforeLast('.')} line $lineNumber"
        return GitLabIssueRequest(
            title = "TODO: $filename - $todoText",
            description = GitLabIssueDescription.build(linkText, sourcePermalink, todoText),
            labels = labels,
        )
    }

    private fun validateSettings(baseUrl: String, projectIdOrPath: String, token: String?): String? = when {
        baseUrl.isBlank() -> "GitLab base URL is not configured."
        !isValidBaseUrl(baseUrl) -> "Enter an HTTPS GitLab URL without credentials, query or fragment."
        projectIdOrPath.isBlank() -> "GitLab project ID or project path is not configured."
        token.isNullOrBlank() -> "GitLab private token is not configured."
        else -> null
    }

    private fun showError(project: Project, message: String) {
        ApplicationManager.getApplication().invokeLater {
            Messages.showErrorDialog(project, message, "GitLab TODOs")
        }
    }
}

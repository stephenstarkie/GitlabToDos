package com.github.stephenstarkie.gitlabtodos.actions

import com.github.stephenstarkie.gitlabtodos.editor.EditorLines
import com.github.stephenstarkie.gitlabtodos.git.GitService
import com.github.stephenstarkie.gitlabtodos.gitlab.GitLabProjectUrl
import com.github.stephenstarkie.gitlabtodos.settings.AppSettings
import com.github.stephenstarkie.gitlabtodos.todo.GitLabIssueReferenceParser
import com.github.stephenstarkie.gitlabtodos.toolWindow.GitLabIssueToolWindowService
import com.github.stephenstarkie.gitlabtodos.toolWindow.JcefSupport
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VirtualFile

object OpenGitLabIssueInIdeHandler {
    fun isAvailable(editor: Editor): Boolean =
        EditorLines.currentLineText(editor)?.let { GitLabIssueReferenceParser.parse(it) } != null

    fun openIssueFromCurrentLine(project: Project, editor: Editor, file: VirtualFile) {
        val lineText = EditorLines.currentLineText(editor)
        val issueIid = lineText?.let { GitLabIssueReferenceParser.parse(it) }
        if (issueIid == null) {
            showError(project, "Current line does not contain a GitLab issue reference.")
            return
        }

        val settings = service<AppSettings>().state
        ApplicationManager.getApplication().executeOnPooledThread {
            val projectUrl = project.service<GitService>()
                .resolveWebProjectUrl(
                    file = file,
                    gitLabProjectUrl = GitLabProjectUrl.fromSettings(settings.gitLabBaseUrl, settings.projectIdOrPath),
                )
                .getOrElse {
                    showError(project, "Could not resolve GitLab project URL: ${it.message}")
                    return@executeOnPooledThread
                }
            val issueUrl = "$projectUrl/-/issues/$issueIid"

            ApplicationManager.getApplication().invokeLater {
                if (!JcefSupport.isAvailable()) {
                    showJcefUnavailableError(project)
                    return@invokeLater
                }

                try {
                    project.service<GitLabIssueToolWindowService>().openIssue(issueIid, issueUrl)
                } catch (_: LinkageError) {
                    showJcefUnavailableError(project)
                }
            }
        }
    }

    private fun showJcefUnavailableError(project: Project) {
        showError(project, "The embedded IDE browser is not available in this IDE runtime.")
    }

    private fun showError(project: Project, message: String) {
        ApplicationManager.getApplication().invokeLater {
            Messages.showErrorDialog(project, message, "GitLab TODOs")
        }
    }
}

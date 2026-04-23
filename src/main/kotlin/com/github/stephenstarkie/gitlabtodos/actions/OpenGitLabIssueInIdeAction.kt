package com.github.stephenstarkie.gitlabtodos.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys

class OpenGitLabIssueInIdeAction : AnAction() {
    override fun update(event: AnActionEvent) {
        val editor = event.getData(CommonDataKeys.EDITOR)
        val project = event.getData(CommonDataKeys.PROJECT)
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE)

        event.presentation.isEnabledAndVisible =
            project != null && file != null && editor?.let { OpenGitLabIssueInIdeHandler.isAvailable(it) } == true
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.getData(CommonDataKeys.PROJECT) ?: return
        val editor = event.getData(CommonDataKeys.EDITOR) ?: return
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        OpenGitLabIssueInIdeHandler.openIssueFromCurrentLine(project, editor, file)
    }
}

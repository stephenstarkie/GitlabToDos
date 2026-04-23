package com.github.stephenstarkie.gitlabtodos.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys

// GitLab #169: Once more unto the todo
class CreateGitLabIssueFromTodoAction : AnAction() {
    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible =
            event.getData(CommonDataKeys.PROJECT) != null &&
                event.getData(CommonDataKeys.EDITOR) != null &&
                event.getData(CommonDataKeys.VIRTUAL_FILE) != null
    }

    // GitLab #170: How doe shti work
    override fun actionPerformed(event: AnActionEvent) {
        val project = event.getData(CommonDataKeys.PROJECT) ?: return
        val editor = event.getData(CommonDataKeys.EDITOR) ?: return
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        CreateGitLabIssueFromTodoHandler.createIssueFromCurrentLine(project, editor, file)
    }
}

package com.github.stephenstarkie.gitlabtodos.intentions

import com.github.stephenstarkie.gitlabtodos.actions.OpenGitLabIssueInIdeHandler
import com.intellij.codeInsight.intention.IntentionAction
import com.intellij.codeInsight.intention.HighPriorityAction
import com.intellij.codeInsight.intention.preview.IntentionPreviewInfo
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiFile
import com.intellij.util.IncorrectOperationException

class OpenGitLabIssueInIdeIntention : IntentionAction, HighPriorityAction, DumbAware {
    override fun getText(): String = "Open GitLab Issue in IDE"

    override fun getFamilyName(): String = "GitLab TODOs"

    override fun isAvailable(project: Project, editor: Editor, file: PsiFile): Boolean =
        file.virtualFile != null && OpenGitLabIssueInIdeHandler.isAvailable(editor)

    @Throws(IncorrectOperationException::class)
    override fun invoke(project: Project, editor: Editor, file: PsiFile) {
        val virtualFile = file.virtualFile ?: return
        OpenGitLabIssueInIdeHandler.openIssueFromCurrentLine(project, editor, virtualFile)
    }

    override fun startInWriteAction(): Boolean = false

    override fun generatePreview(project: Project, editor: Editor, file: PsiFile): IntentionPreviewInfo =
        IntentionPreviewInfo.EMPTY
}

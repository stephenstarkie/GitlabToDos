package com.github.stephenstarkie.gitlabtodos.editor

import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.util.TextRange

object EditorLines {
    fun currentLineIndex(editor: Editor): Int = editor.caretModel.logicalPosition.line

    fun currentLineText(editor: Editor): String? = lineText(editor.document, currentLineIndex(editor))

    fun lineText(document: Document, lineIndex: Int): String? {
        if (lineIndex < 0 || lineIndex >= document.lineCount) {
            return null
        }

        val startOffset = document.getLineStartOffset(lineIndex)
        val endOffset = document.getLineEndOffset(lineIndex)
        return document.getText(TextRange(startOffset, endOffset))
    }
}

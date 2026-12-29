package com.github.stephenstarkie.gitlabtodos.toolWindow

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.ui.content.ContentFactory
import com.intellij.ui.jcef.JBCefBrowser
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import javax.swing.JButton
import javax.swing.JPanel

@Service(Service.Level.PROJECT)
class GitLabIssueToolWindowService(private val project: Project) {
    fun openIssue(issueIid: Long, issueUrl: String) {
        val toolWindow = ToolWindowManager.getInstance(project).getToolWindow(TOOL_WINDOW_ID)
            ?: error("GitLab Issues tool window is not registered.")

        val contentManager = toolWindow.contentManager
        val displayName = "#$issueIid"
        val existingContent = contentManager.contents.firstOrNull { it.displayName == displayName }

        if (existingContent != null) {
            contentManager.setSelectedContent(existingContent, true)
            toolWindow.show()
            return
        }

        // Construct JCEF before changing the tool-window state. If JCEF is unavailable, the caller can
        // report the problem without leaving an empty tool window configured to hide itself.
        val browser = JBCefBrowser(issueUrl)
        toolWindow.isAvailable = true
        toolWindow.setToHideOnEmptyContent(true)
        val openInBrowserButton = JButton("Open in Browser").apply {
            addActionListener { BrowserUtil.browse(issueUrl) }
        }
        lateinit var content: com.intellij.ui.content.Content
        val closeTabButton = JButton("Close Tab").apply {
            addActionListener { contentManager.removeContent(content, true) }
        }
        val toolbar = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty(6)
            val actions = JPanel().apply {
                add(openInBrowserButton)
                add(closeTabButton)
            }
            add(actions, BorderLayout.WEST)
        }
        val contentPanel = JPanel(BorderLayout()).apply {
            add(toolbar, BorderLayout.NORTH)
            add(browser.component, BorderLayout.CENTER)
        }
        content = ContentFactory.getInstance()
            .createContent(contentPanel, displayName, false)
        content.isCloseable = true
        content.setDisposer {
            browser.dispose()
        }

        contentManager.addContent(content)
        contentManager.setSelectedContent(content, true)
        toolWindow.show()
    }

    companion object {
        private const val TOOL_WINDOW_ID = "GitLab Issues"
    }
}

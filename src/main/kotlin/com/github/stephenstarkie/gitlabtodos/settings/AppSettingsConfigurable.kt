package com.github.stephenstarkie.gitlabtodos.settings

import com.intellij.openapi.components.service
import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBPasswordField
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class AppSettingsConfigurable : Configurable {
    private val settings = service<AppSettings>()
    private val secretStore = service<SecretStore>()

    private var panel: JPanel? = null
    private val baseUrlField = JBTextField()
    private val projectField = JBTextField()
    private val labelsField = JBTextField()
    private val tokenField = JBPasswordField()

    override fun getDisplayName(): String = "GitLab TODOs"

    override fun createComponent(): JComponent {
        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent("GitLab base URL:", baseUrlField)
            .addLabeledComponent("Project ID or path:", projectField)
            .addLabeledComponent("Default labels:", labelsField)
            .addLabeledComponent("Private token:", tokenField)
            .addComponentFillVertically(JPanel(), 0)
            .panel
        reset()
        return panel!!
    }

    override fun isModified(): Boolean {
        val state = settings.state
        return baseUrlField.text != state.gitLabBaseUrl ||
            projectField.text != state.projectIdOrPath ||
            labelsField.text != state.defaultLabels ||
            String(tokenField.password) != (secretStore.getGitLabToken() ?: "")
    }

    override fun apply() {
        settings.loadState(
            AppSettingsState(
                gitLabBaseUrl = baseUrlField.text.trim(),
                projectIdOrPath = projectField.text.trim(),
                defaultLabels = labelsField.text.trim(),
            ),
        )
        secretStore.setGitLabToken(String(tokenField.password))
    }

    override fun reset() {
        val state = settings.state
        baseUrlField.text = state.gitLabBaseUrl
        projectField.text = state.projectIdOrPath
        labelsField.text = state.defaultLabels
        tokenField.text = secretStore.getGitLabToken() ?: ""
    }

    override fun disposeUIResources() {
        panel = null
    }
}

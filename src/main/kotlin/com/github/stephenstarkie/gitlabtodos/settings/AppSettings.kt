package com.github.stephenstarkie.gitlabtodos.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

data class AppSettingsState(
    var gitLabBaseUrl: String = "",
    var projectIdOrPath: String = "",
    var defaultLabels: String = "",
)

@Service(Service.Level.APP)
@State(name = "GitlabToDosSettings", storages = [Storage("GitlabToDosSettings.xml")])
class AppSettings : PersistentStateComponent<AppSettingsState> {
    private var state = AppSettingsState()

    override fun getState(): AppSettingsState = state

    override fun loadState(state: AppSettingsState) {
        this.state = state
    }
}

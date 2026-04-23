package com.github.stephenstarkie.gitlabtodos.settings

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.Credentials
import com.intellij.ide.passwordSafe.PasswordSafe
import com.intellij.openapi.components.Service

@Service(Service.Level.APP)
class SecretStore {
    private val attributes = CredentialAttributes("GitlabToDos.GitLabToken")

    fun getGitLabToken(): String? =
        PasswordSafe.instance.getPassword(attributes)?.takeIf { it.isNotBlank() }

    fun setGitLabToken(token: String) {
        val credentials = token.takeIf { it.isNotBlank() }?.let { Credentials("GitLab", it) }
        PasswordSafe.instance.set(attributes, credentials)
    }
}

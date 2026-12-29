package com.github.stephenstarkie.gitlabtodos.git

import junit.framework.TestCase.assertEquals
import org.junit.Test

class GitRemoteUrlConverterTest {
    @Test
    fun removesCredentialsAndQueryFromPermalinks() {
        assertEquals(
            "https://example.org:8443/team/project",
            GitRemoteUrlConverter.toWebProjectUrl("https://user:secret@example.org:8443/team/project.git?token=test", null),
        )
    }

    @Test
    fun convertsHttpsRemote() {
        assertEquals(
            "https://gitlab.example.com/group/project",
            GitRemoteUrlConverter.toWebProjectUrl("https://gitlab.example.com/group/project.git", null),
        )
    }

    @Test
    fun convertsScpLikeSshRemote() {
        assertEquals(
            "https://gitlab.example.com/group/project",
            GitRemoteUrlConverter.toWebProjectUrl("git@gitlab.example.com:group/project.git", "https://gitlab.example.com"),
        )
    }
}

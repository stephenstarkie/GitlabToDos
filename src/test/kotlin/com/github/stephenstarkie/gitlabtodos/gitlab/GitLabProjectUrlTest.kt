package com.github.stephenstarkie.gitlabtodos.gitlab

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class GitLabProjectUrlTest {
    @Test
    fun buildsProjectUrlFromBaseUrlAndProjectPath() {
        assertEquals(
            "https://gitlab.com/channelminer/cellminder",
            GitLabProjectUrl.fromSettings("https://gitlab.com/", "channelminer/cellminder"),
        )
    }

    @Test
    fun cannotBuildProjectUrlFromNumericProjectId() {
        assertNull(GitLabProjectUrl.fromSettings("https://gitlab.com", "123456"))
    }
}

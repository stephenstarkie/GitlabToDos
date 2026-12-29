package com.github.stephenstarkie.gitlabtodos.gitlab

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitLabServerTest {
    @Test
    fun acceptsSelfManagedServers() {
        assertTrue(isValidBaseUrl("https://gitlab.example.org:8443/team/"))
    }

    @Test
    fun rejectsInsecureOrAmbiguousDestinations() {
        listOf("http://example.org", "https://user:secret@example.org", "https://example.org?x",
            "https://example.org#x", "https:///path", "bad url").forEach {
            assertFalse(it, isValidBaseUrl(it))
        }
    }
}

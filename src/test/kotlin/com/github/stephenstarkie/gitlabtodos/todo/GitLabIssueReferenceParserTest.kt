package com.github.stephenstarkie.gitlabtodos.todo

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class GitLabIssueReferenceParserTest {
    @Test
    fun parsesGitLabIssueReference() {
        assertEquals(164L, GitLabIssueReferenceParser.parse("// GitLab #164: What should we do here?"))
    }

    @Test
    fun rejectsLinesWithoutGitLabIssueReference() {
        assertNull(GitLabIssueReferenceParser.parse("// TODO: What should we do here?"))
    }
}

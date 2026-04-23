package com.github.stephenstarkie.gitlabtodos.gitlab

import junit.framework.TestCase.assertEquals
import org.junit.Test

class GitLabIssueDescriptionTest {
    @Test
    fun buildsSingleLineMarkdownLink() {
        assertEquals(
            "[RemotableGenerator line 160](https://gitlab.com/channelminer/cellminder/-/blob/7f2008/CellMinder.Remoting.Generators/RemotableGenerator.cs#L160) - We need to check that the interface is partial otherwise nothing will work.",
            GitLabIssueDescription.build(
                "RemotableGenerator line 160",
                "https://gitlab.com/channelminer/cellminder/-/blob/7f2008/CellMinder.Remoting.Generators/RemotableGenerator.cs#L160",
                "We need to check that the interface is partial otherwise nothing will work.",
            ),
        )
    }
}

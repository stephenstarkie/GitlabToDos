package com.github.stephenstarkie.gitlabtodos.todo

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class TodoLineParserTest {
    @Test
    fun parsesSingleLineTodoComment() {
        val todo = TodoLineParser.parse("    // TODO: Strongly suspect that this will just keep growing")

        assertEquals("    ", todo?.indent)
        assertEquals("Strongly suspect that this will just keep growing", todo?.text)
    }

    @Test
    fun rejectsNonTodoLine() {
        assertNull(TodoLineParser.parse("// GitLab #123: already converted"))
    }
}

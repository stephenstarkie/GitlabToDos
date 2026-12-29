package com.github.stephenstarkie.gitlabtodos.toolWindow

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JcefSupportTest {
    @Test
    fun `reports available when support check succeeds`() {
        assertTrue(JcefSupport.safelyCheck { true })
    }

    @Test
    fun `reports unavailable when support check returns false`() {
        assertFalse(JcefSupport.safelyCheck { false })
    }

    @Test
    fun `reports unavailable when JCEF classes cannot be linked`() {
        assertFalse(JcefSupport.safelyCheck { throw NoClassDefFoundError("com/intellij/ui/jcef/JBCefApp") })
    }

    @Test
    fun `reports unavailable when JCEF cannot be loaded reflectively`() {
        assertFalse(JcefSupport.safelyCheck { throw ClassNotFoundException("com.intellij.ui.jcef.JBCefApp") })
    }
}

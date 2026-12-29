package com.github.stephenstarkie.gitlabtodos.toolWindow

object JcefSupport {
    private const val JCEF_APP_CLASS = "com.intellij.ui.jcef.JBCefApp"

    fun isAvailable(): Boolean = safelyCheck {
        val jcefApp = Class.forName(JCEF_APP_CLASS, false, javaClass.classLoader)
        val isSupported = jcefApp.getMethod("isSupported")
        isSupported.invoke(null) == true
    }

    internal fun safelyCheck(check: () -> Boolean): Boolean = try {
        check()
    } catch (_: ReflectiveOperationException) {
        false
    } catch (_: LinkageError) {
        false
    } catch (_: SecurityException) {
        false
    }
}

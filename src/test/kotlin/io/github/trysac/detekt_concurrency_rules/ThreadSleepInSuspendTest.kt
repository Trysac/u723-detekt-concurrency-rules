package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ThreadSleepInSuspendTest {
    private val rule = ThreadSleepInSuspend(Config.empty)

    @Test
    fun `reports Thread sleep in suspend function`() {
        val code = """
            suspend fun foo() {
                Thread.sleep(100)
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
        assertEquals(
            "Thread.sleep in suspend function blocks the thread; use delay instead",
            findings[0].message,
        )
    }

    @Test
    fun `reports Thread sleep in suspend function with variable argument`() {
        val code = """
            suspend fun foo(duration: Long) {
                Thread.sleep(duration)
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
    }

    @Test
    fun `does not report Thread sleep in non-suspend function`() {
        val code = """
            fun foo() {
                Thread.sleep(100)
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `does not report delay in suspend function`() {
        val code = """
            suspend fun foo() {
                delay(100)
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }
}

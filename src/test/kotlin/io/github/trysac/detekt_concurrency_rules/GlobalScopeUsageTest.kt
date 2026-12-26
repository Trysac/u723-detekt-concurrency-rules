package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GlobalScopeUsageTest {
    private val rule = GlobalScopeUsage(Config.empty)

    @Test
    fun `reports GlobalScope launch`() {
        val code = """
            fun foo() {
                GlobalScope.launch { }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
        assertEquals(
            "GlobalScope breaks structured concurrency: use a scope with a lifecycle",
            findings[0].message,
        )
    }

    @Test
    fun `reports GlobalScope async`() {
        val code = """
            fun foo() {
                GlobalScope.async { }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
        assertEquals(
            "GlobalScope breaks structured concurrency: use a scope with a lifecycle",
            findings[0].message,
        )
    }

    @Test
    fun `does not report coroutineScope launch`() {
        val code = """
            suspend fun foo() {
                coroutineScope { launch { } }
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `does not report other GlobalScope usage`() {
        val code = """
            fun foo() {
                println(GlobalScope)
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }
}

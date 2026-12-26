package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.test.TestConfig
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class RuleActivationTest {
    @Test
    fun `each rule can be switched off with active false`() {
        val configSnippet =
            """
            concurrency:
              GlobalScopeUsage:
                active: false
            """.trimIndent()
        assertFalse(configSnippet.isBlank())
        val disabled = TestConfig("active" to false)
        val rules =
            listOf(
                GlobalScopeUsage(disabled),
                HardcodedDispatcher(disabled),
                RunBlockingInSuspend(disabled),
                SwallowedCancellation(disabled),
                ThreadSleepInSuspend(disabled),
            )
        rules.forEach { rule ->
            assertFalse(rule.active, "rule ${rule.ruleId} must be inactive")
        }
    }
}

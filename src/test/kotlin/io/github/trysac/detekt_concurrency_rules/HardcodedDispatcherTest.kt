package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HardcodedDispatcherTest {
    private val rule = HardcodedDispatcher(Config.empty)

    @Test
    fun `reports withContext Dispatchers IO inside function`() {
        val code = """
            suspend fun foo() {
                withContext(Dispatchers.IO) { }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
        assertEquals(
            "Hardcoded dispatcher: use a dispatcher that can be injected",
            findings[0].message,
        )
    }

    @Test
    fun `reports withContext Dispatchers IO in nested lambda`() {
        val code = """
            suspend fun foo() {
                run { withContext(Dispatchers.IO) { } }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
    }

    @Test
    fun `does not report Dispatchers IO as default parameter`() {
        val code = """
            suspend fun foo(dispatcher: CoroutineDispatcher = Dispatchers.IO) { }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `does not report other withContext dispatchers`() {
        val code = """
            suspend fun foo() {
                withContext(Dispatchers.Default) { }
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }
}

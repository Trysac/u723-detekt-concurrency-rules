package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SwallowedCancellationTest {
    private val rule = SwallowedCancellation(Config.empty)

    @Test
    fun `reports catch Exception without rethrow in suspend function`() {
        val code = """
            suspend fun foo() {
                try {
                    someSuspendingCall()
                } catch (e: Exception) {
                    println("error")
                }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
        assertEquals(
            "Swallowed cancellation: catching Exception hides CancellationException",
            findings[0].message,
        )
    }

    @Test
    fun `reports catch Throwable without rethrow`() {
        val code = """
            suspend fun foo() {
                try {
                    someSuspendingCall()
                } catch (e: Throwable) {
                    println("error")
                }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
    }

    @Test
    fun `does not report if catch rethrows`() {
        val code = """
            suspend fun foo() {
                try {
                    someSuspendingCall()
                } catch (e: Exception) {
                    throw e
                }
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `does not report if preceding CancellationException catch rethrows`() {
        val code = """
            suspend fun foo() {
                try {
                    someSuspendingCall()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    println("error")
                }
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `does not report when CancellationException is rethrown inline`() {
        val code = """
            suspend fun foo() {
                try {
                    someSuspendingCall()
                } catch (e: CancellationException) { throw e } catch (e: Exception) {
                    println("error")
                }
            }
        """
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not report in non-suspend function`() {
        val code = """
            fun foo() {
                try {
                    someCall()
                } catch (e: Exception) {
                    println("error")
                }
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `reports a qualified broad type`() {
        val code = """
            suspend fun foo() {
                try {
                    someSuspendingCall()
                } catch (e: java.lang.Exception) {
                    println("error")
                }
            }
        """
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not report a narrow exception type`() {
        val code = """
            suspend fun foo() {
                try {
                    someSuspendingCall()
                } catch (e: IOException) {
                    println("error")
                }
            }
        """
        assertEquals(0, rule.lint(code).size)
    }
}

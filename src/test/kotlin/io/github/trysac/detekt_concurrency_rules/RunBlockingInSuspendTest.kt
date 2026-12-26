package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RunBlockingInSuspendTest {
    private val rule = RunBlockingInSuspend(Config.empty)

    @Test
    fun `reports runBlocking in suspend function`() {
        val code = """
            suspend fun foo() {
                runBlocking { }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
        assertEquals(
            "runBlocking in suspend function blocks the calling thread; use a suspending alternative",
            findings[0].message,
        )
    }

    @Test
    fun `reports runBlocking in suspend function with lambda`() {
        val code = """
            suspend fun foo() {
                runBlocking { println("blocking") }
            }
        """
        val findings = rule.lint(code)
        assertEquals(1, findings.size)
    }

    @Test
    fun `does not report runBlocking in non-suspend function`() {
        val code = """
            fun main() {
                runBlocking { }
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `does not report runBlocking in class property initializer`() {
        val code = """
            class Foo {
                val x = runBlocking { 1 }
            }
        """
        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }
}

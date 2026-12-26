package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSetProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.ServiceLoader

class ProviderTest {
    @Test
    fun `loads provider via ServiceLoader and returns five rules`() {
        val loader = ServiceLoader.load(RuleSetProvider::class.java)
        val provider = loader.first { it.ruleSetId == "concurrency" }
        val ruleSet = provider.instance(Config.empty)
        assertEquals(5, ruleSet.rules.size)
    }

    @Test
    fun `provider is registered in the service descriptor`() {
        val descriptor = "META-INF/services/io.gitlab.arturbosch.detekt.api.RuleSetProvider"
        val providers =
            javaClass.classLoader
                .getResourceAsStream(descriptor)
                ?.bufferedReader()
                ?.use { it.readLines() }
                ?.filter { line -> line.isNotBlank() }
        assertEquals(
            listOf("io.github.trysac.detekt_concurrency_rules.ConcurrencyRuleSetProvider"),
            providers,
        )
    }
}

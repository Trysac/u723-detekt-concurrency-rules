package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

/**
 * Provides the `concurrency` rule set containing all structured concurrency rules.
 */
class ConcurrencyRuleSetProvider : RuleSetProvider {
    override val ruleSetId: String = "concurrency"

    override fun instance(config: Config): RuleSet =
        RuleSet(
            ruleSetId,
            listOf(
                GlobalScopeUsage(config),
                HardcodedDispatcher(config),
                RunBlockingInSuspend(config),
                SwallowedCancellation(config),
                ThreadSleepInSuspend(config),
            ),
        )
}

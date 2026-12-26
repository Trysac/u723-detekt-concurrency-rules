package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Reports `runBlocking` calls inside suspend functions.
 *
 * `runBlocking` blocks the current thread, which is not allowed in suspend functions and
 * defeats the purpose of coroutines.
 */
class RunBlockingInSuspend(
    config: Config = Config.empty,
) : ConcurrencyRule(config) {
    override val issue: Issue =
        Issue(
            javaClass.simpleName,
            Severity.CodeSmell,
            "runBlocking should not be used in suspend functions.",
            Debt.FIVE_MINS,
        )

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeExpression?.text == "runBlocking" && isInsideSuspendFunction) {
            report(
                CodeSmell(
                    issue,
                    Entity.from(expression),
                    "runBlocking in suspend function blocks the calling thread; use a suspending alternative",
                ),
            )
        }
    }
}

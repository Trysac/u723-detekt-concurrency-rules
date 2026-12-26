package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression

/**
 * Reports usages of `GlobalScope.launch` and `GlobalScope.async`.
 *
 * Using `GlobalScope` breaks structured concurrency because the coroutine is not bound to a
 * parent scope and may outlive the component that started it.
 */
class GlobalScopeUsage(
    config: Config = Config.empty,
) : ConcurrencyRule(config) {
    override val issue: Issue =
        Issue(
            javaClass.simpleName,
            Severity.CodeSmell,
            "GlobalScope breaks structured concurrency.",
            Debt.FIVE_MINS,
        )

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val calleeName = expression.calleeExpression?.text
        val receiverName = (expression.parent as? KtDotQualifiedExpression)?.receiverExpression?.text
        if (receiverName == "GlobalScope" && (calleeName == "launch" || calleeName == "async")) {
            report(
                CodeSmell(
                    issue,
                    Entity.from(expression),
                    "GlobalScope breaks structured concurrency: use a scope with a lifecycle",
                ),
            )
        }
    }
}

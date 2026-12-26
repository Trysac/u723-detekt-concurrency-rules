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
 * Reports `Thread.sleep` calls inside suspend functions.
 *
 * Blocking a thread in a suspend function is not allowed because it blocks the underlying
 * thread and can cause starvation. Use `delay` instead.
 */
class ThreadSleepInSuspend(
    config: Config = Config.empty,
) : ConcurrencyRule(config) {
    override val issue: Issue =
        Issue(
            javaClass.simpleName,
            Severity.CodeSmell,
            "Thread.sleep blocks the thread in suspend functions.",
            Debt.FIVE_MINS,
        )

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val calleeName = expression.calleeExpression?.text
        val receiverName = (expression.parent as? KtDotQualifiedExpression)?.receiverExpression?.text
        if (isInsideSuspendFunction && receiverName == "Thread" && calleeName == "sleep") {
            report(
                CodeSmell(
                    issue,
                    Entity.from(expression),
                    "Thread.sleep in suspend function blocks the thread; use delay instead",
                ),
            )
        }
    }
}

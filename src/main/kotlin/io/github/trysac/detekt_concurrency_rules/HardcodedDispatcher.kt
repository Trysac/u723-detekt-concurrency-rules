package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

/**
 * Reports hardcoded `Dispatchers.IO` inside a function body.
 *
 * Hardcoding a dispatcher prevents tests from replacing it with a test dispatcher and
 * makes the code less flexible.
 */
class HardcodedDispatcher(
    config: Config = Config.empty,
) : ConcurrencyRule(config) {
    override val issue: Issue =
        Issue(
            javaClass.simpleName,
            Severity.CodeSmell,
            "Hardcoded dispatcher prevents testing and flexibility.",
            Debt.FIVE_MINS,
        )

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeExpression?.text == "withContext") {
            val firstArgument = expression.valueArguments.firstOrNull()?.getArgumentExpression()
            if (firstArgument?.text == "Dispatchers.IO") {
                // Skip if the expression is inside a default parameter value.
                val isInsideDefaultParameter =
                    expression
                        .getParentOfType<KtParameter>(strict = false)
                        ?.defaultValue != null
                if (!isInsideDefaultParameter) {
                    report(
                        CodeSmell(
                            issue,
                            Entity.from(expression),
                            "Hardcoded dispatcher: use a dispatcher that can be injected",
                        ),
                    )
                }
            }
        }
    }
}

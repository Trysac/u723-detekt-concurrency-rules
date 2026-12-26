package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCatchClause
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtThrowExpression
import org.jetbrains.kotlin.psi.KtTryExpression
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

/**
 * Reports catch blocks for `Exception` or `Throwable` in suspend functions that do not rethrow
 * `CancellationException`.
 *
 * In coroutines, `CancellationException` must be rethrown. Catching `Exception` swallows it,
 * leading to coroutine leaks and incorrect cancellation behaviour.
 */
class SwallowedCancellation(
    config: Config = Config.empty,
) : ConcurrencyRule(config) {
    override val issue: Issue =
        Issue(
            javaClass.simpleName,
            Severity.CodeSmell,
            "Catching Exception or Throwable in suspend functions may swallow CancellationException.",
            Debt.FIVE_MINS,
        )

    override fun visitCatchSection(catchClause: KtCatchClause) {
        super.visitCatchSection(catchClause)
        if (isInsideSuspendFunction && swallowsCancellation(catchClause)) {
            report(
                CodeSmell(
                    issue,
                    Entity.from(catchClause),
                    "Swallowed cancellation: catching Exception hides CancellationException",
                ),
            )
        }
    }

    private fun swallowsCancellation(catchClause: KtCatchClause): Boolean {
        val parameterType = catchClause.catchParameter?.typeReference?.text
        val parameterName = catchClause.catchParameter?.name
        if (parameterType == null || parameterName == null) return false
        return parameterType.substringAfterLast('.') in BROAD_TYPES &&
            !rethrowsParameter(catchClause.catchBody, parameterName) &&
            !hasPrecedingRethrowingCancellationCatch(catchClause)
    }

    private fun hasPrecedingRethrowingCancellationCatch(catchClause: KtCatchClause): Boolean {
        val tryExpression = catchClause.getParentOfType<KtTryExpression>(strict = false)
        val precedingCatches = tryExpression?.catchClauses?.takeWhile { it != catchClause }.orEmpty()
        return precedingCatches.any { precedingCatch ->
            val type = precedingCatch.catchParameter?.typeReference?.text
            val name = precedingCatch.catchParameter?.name
            type != null &&
                name != null &&
                type.endsWith("CancellationException") &&
                rethrowsParameter(precedingCatch.catchBody, name)
        }
    }

    private fun rethrowsParameter(
        body: KtExpression?,
        parameterName: String,
    ): Boolean {
        val throwExpressions = body?.collectDescendantsOfType<KtThrowExpression>()
        return throwExpressions?.any { it.thrownExpression?.text == parameterName } == true
    }

    private companion object {
        val BROAD_TYPES = setOf("Exception", "Throwable")
    }
}

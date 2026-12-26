package io.github.trysac.detekt_concurrency_rules

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtNamedFunction

/**
 * Base class for rules that need to know if they are inside a `suspend` function.
 *
 * Maintains a stack of boolean values representing the suspend status of the current
 * lexical context. Each named function pushes its suspend modifier onto the stack when
 * visited, and pops it after its body has been processed.
 */
abstract class ConcurrencyRule(
    config: Config,
) : Rule(config) {
    abstract override val issue: Issue

    private val suspendStack = ArrayDeque<Boolean>()

    /**
     * Returns `true` if the current PSI element is lexically inside a suspend function.
     */
    protected val isInsideSuspendFunction: Boolean
        get() = suspendStack.lastOrNull() == true

    override fun visitNamedFunction(function: KtNamedFunction) {
        suspendStack.addLast(function.hasModifier(KtTokens.SUSPEND_KEYWORD))
        try {
            super.visitNamedFunction(function)
        } finally {
            suspendStack.removeLast()
        }
    }
}

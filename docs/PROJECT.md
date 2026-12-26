# Project record

## Objective

Detekt rule set for structured concurrency in Kotlin: reports GlobalScope usage, hardcoded dispatchers, runBlocking in suspend functions, swallowed cancellation and Thread.sleep in suspend functions.

## Scope

- In scope: the Detekt rule set with id `concurrency` and five rules: `GlobalScopeUsage`, `HardcodedDispatcher`, `RunBlockingInSuspend`, `SwallowedCancellation`, `ThreadSleepInSuspend`; the `ConcurrencyRuleSetProvider` registered through `META-INF/services/io.gitlab.arturbosch.detekt.api.RuleSetProvider`; JUnit 5 tests using `detekt-test`; README and docs.
- Out of scope: automatic correction, type resolution, Android-specific rules, and publishing to a registry (metadata and dry run are prepared, but no upload is performed).

## Timeline

| Date | Event                                                 |
| ---- | ----------------------------------------------------- |
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric                  | Value               |
| ----------------------- | ------------------- |
| Tokens (input / output) | 920109 / 101030     |
| Hours (human)           | pending measurement |
| Cost (USD)              | 0.1193              |

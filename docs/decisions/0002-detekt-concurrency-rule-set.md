# Detekt concurrency rule set

Status: accepted (generated, pending human review)

## Context

Coroutine misuse such as using GlobalScope, hardcoding dispatchers, calling runBlocking in suspend functions, catching exceptions without rethrowing CancellationException, and using Thread.sleep in suspend functions are common problems that can lead to resource leaks and incorrect cancellation.

## Decision

Implement a Detekt rule set with five rules that detect these patterns using syntax analysis only (no type resolution). The rule set is registered via ServiceLoader and can be integrated into any Detekt-enabled project.

## Consequences

The rule set provides early detection of concurrency issues in CI. Because it uses syntax only, it may produce false positives or negatives; these are documented. The rules rely on writing idiomatic Kotlin and may not catch all variants.

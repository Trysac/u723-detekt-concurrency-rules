# Architecture

This document describes the architecture of the `detekt-concurrency-rules` library.

The library is a Detekt rule set that enforces structured concurrency best practices in Kotlin code. It consists of:

- Five rule implementations:
  - `GlobalScopeUsage`
  - `HardcodedDispatcher`
  - `RunBlockingInSuspend`
  - `SwallowedCancellation`
  - `ThreadSleepInSuspend`
- A rule set provider `ConcurrencyRuleSetProvider` that registers the rules under the id `concurrency`.
- A service loader file so Detekt can discover the provider automatically.

## Rule design

All rules extend `ConcurrencyRule`, which is an abstract base class that manages a stack to track whether the current PSI element is inside a `suspend` function. This is needed by `RunBlockingInSuspend`, `SwallowedCancellation`, and `ThreadSleepInSuspend`.

Each rule overrides the appropriate `visit*` method from the Kotlin PSI visitor and reports findings using Detekt's `report` function with a `CodeSmell`.

The rules are purely syntactic and do not use type resolution. This means they can run on source files without requiring the project's classpath, but it also leads to some false positives and negatives as documented in the README.

## Testing

Tests are written using JUnit 5 and the `detekt-test` library. Each rule has a dedicated test class with at least two positive and two negative cases. The provider is tested using `ServiceLoader` to ensure it is discoverable and returns exactly five rules.

## Future work

- Add type resolution to improve accuracy.
- Support auto-correction (not currently implemented).

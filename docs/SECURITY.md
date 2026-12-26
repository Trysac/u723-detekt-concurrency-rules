# Security

This library is a static analysis Detekt rule set. It reads Kotlin source through the Kotlin PSI and reports findings; it performs no network access and no runtime I/O.

## Defended

- The rules operate on source syntax only and do not execute analyzed code.
- `HardcodedDispatcher` skips `Dispatchers.IO` in default parameter values.
- `SwallowedCancellation` skips a broad catch when the catch body rethrows the caught parameter or when a preceding `CancellationException` catch rethrows it.
- The rule set is discovered through the standard `RuleSetProvider` service descriptor.

## Not defended

- No type resolution: type aliases, imported aliases and receivers not written as the exact text `GlobalScope`, `Dispatchers.IO` or `Thread` are not recognised.
- `GlobalScopeUsage` checks receiver text `GlobalScope` and callee `launch` or `async`; other `GlobalScope` uses are not reported.
- `HardcodedDispatcher` checks the first argument text exactly `Dispatchers.IO` inside `withContext`; other dispatchers or injected values are not reported.
- `RunBlockingInSuspend` and `ThreadSleepInSuspend` rely on the lexical suspend-function stack in `ConcurrencyRule`; calls outside a `suspend` function are not reported.
- `SwallowedCancellation` checks catch parameter type simple names `Exception` and `Throwable`; rethrow detection looks for `throw <parameterName>` in the catch body and for a preceding `CancellationException` catch that rethrows its parameter. Wrapping or propagating the exception another way is not recognised.
- No automatic correction, no resource limits beyond the Kotlin PSI, and no sandboxing.

Report security vulnerabilities by opening an issue on the repository.

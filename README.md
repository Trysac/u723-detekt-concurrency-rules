# detekt-concurrency-rules

[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A [Detekt](https://detekt.dev/) rule set for structured concurrency in Kotlin. Coroutine mistakes compile and pass review: a job that outlives its scope, a dispatcher a test cannot replace, a caught cancellation. This rule set reports them in the static analysis a project already runs.

It provides five rules:

- `GlobalScopeUsage` – reports `GlobalScope.launch` and `GlobalScope.async`
- `HardcodedDispatcher` – reports `withContext(Dispatchers.IO)` inside a function body
- `RunBlockingInSuspend` – reports `runBlocking` inside `suspend` functions
- `SwallowedCancellation` – reports catching `Exception`/`Throwable` in a `suspend` function when `CancellationException` is not rethrown
- `ThreadSleepInSuspend` – reports `Thread.sleep` inside `suspend` functions

The rule set id is `concurrency`, and each rule can be disabled individually with `active: false`. Security notes are in [docs/SECURITY.md](docs/SECURITY.md).

## Installation

The project is not yet published to Maven Central. To use it, clone the repository, publish it to your local Maven repository, and add it as a dependency.

### Build and publish locally

```bash
git clone https://github.com/Trysac/u723-detekt-concurrency-rules.git
cd u723-detekt-concurrency-rules
./gradlew publishToMavenLocal
```

Then add the dependency to your project:

```kotlin
repositories {
    mavenLocal()
}

dependencies {
    detektPlugins("io.github.trysac:detekt-concurrency-rules:0.1.0")
}
```

## Usage

Enable the rule set in your `detekt.yml`:

```yaml
concurrency:
  active: true
```

If you prefer, you can enable rules individually:

```yaml
concurrency:
  GlobalScopeUsage:
    active: true
  HardcodedDispatcher:
    active: true
  RunBlockingInSuspend:
    active: true
  SwallowedCancellation:
    active: true
  ThreadSleepInSuspend:
    active: true
```

## Public API

Package: `io.github.trysac.detekt_concurrency_rules`.

- `ConcurrencyRuleSetProvider` implements `RuleSetProvider`, has `ruleSetId = "concurrency"`, and returns a `RuleSet` containing the five rules.
- The five public rule classes are `GlobalScopeUsage`, `HardcodedDispatcher`, `RunBlockingInSuspend`, `SwallowedCancellation` and `ThreadSleepInSuspend`. Each extends `ConcurrencyRule` and takes a Detekt `Config`.
- Options: rule set id `concurrency`; any rule can be switched off with `active: false` in Detekt configuration.
- Errors: the rules report findings as Detekt `CodeSmell` entries through `report(...)`; they do not throw for valid Kotlin PSI.
- Limits: the rules are syntactic and do not use type resolution; see [False positives and negatives](#false-positives-and-negatives).

## Rules in detail

### GlobalScopeUsage

**Problem:** Using `GlobalScope` breaks structured concurrency because the coroutine is not bound to a parent scope and may outlive the component that started it.

**Reported:**
```kotlin
fun foo() {
    GlobalScope.launch { }
    GlobalScope.async { }
}
```

**Not reported:**
```kotlin
suspend fun foo() {
    coroutineScope { launch { } }
}
```

### HardcodedDispatcher

**Problem:** Hardcoding `Dispatchers.IO` prevents tests from replacing the dispatcher and makes the code less flexible.

**Reported:**
```kotlin
suspend fun foo() {
    withContext(Dispatchers.IO) { }
}
```

**Not reported:**
```kotlin
suspend fun foo(dispatcher: CoroutineDispatcher = Dispatchers.IO) { }
```

### RunBlockingInSuspend

**Problem:** `runBlocking` blocks the current thread, which is not allowed in suspend functions.

**Reported:**
```kotlin
suspend fun foo() {
    runBlocking { }
}
```

**Not reported:**
```kotlin
fun main() {
    runBlocking { }
}
```

### SwallowedCancellation

**Problem:** Catching `Exception` or `Throwable` in a suspend function can swallow `CancellationException`, breaking coroutine cancellation.

**Reported:**
```kotlin
suspend fun foo() {
    try {
        someSuspendingCall()
    } catch (e: Exception) {
        println("error")
    }
}
```

**Not reported:**
```kotlin
suspend fun foo() {
    try {
        someSuspendingCall()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        println("error")
    }
}
```

### ThreadSleepInSuspend

**Problem:** `Thread.sleep` blocks the underlying thread and can cause starvation. Use `delay` instead.

**Reported:**
```kotlin
suspend fun foo() {
    Thread.sleep(100)
}
```

**Not reported:**
```kotlin
fun foo() {
    Thread.sleep(100)
}
```

## False positives and negatives

Because the rules operate on syntax only (no type resolution), they may miss some cases:

- `HardcodedDispatcher` only detects the exact text `Dispatchers.IO` as the first argument of `withContext`; custom dispatchers or constants are not flagged. It skips expressions inside default parameter values.
- `SwallowedCancellation` detects rethrow only as `throw <caughtParameterName>` in the catch body, or a preceding catch of `CancellationException` that rethrows its parameter by name. Wrapping or propagating the exception another way is not recognised.
- `GlobalScopeUsage` checks the receiver text `GlobalScope` and callee `launch` or `async`; other `GlobalScope` uses are not reported.
- `ThreadSleepInSuspend` checks the receiver text `Thread` and callee `sleep`; other blocking calls are not reported.
- Aliased imports or qualified receivers not written as the exact text `GlobalScope`, `Dispatchers.IO` or `Thread` are not recognised. A qualified broad exception type such as `java.lang.Exception` is recognised by its simple name after the last dot.

## How to verify

Run the full test suite:

```bash
./gradlew test
```

Run lint and coverage:

```bash
./gradlew spotlessCheck detekt koverHtmlReport
```

## License

MIT

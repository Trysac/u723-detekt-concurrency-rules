# detekt-concurrency-rules

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![CI](https://github.com/Trysac/u723-detekt-concurrency-rules/actions/workflows/ci.yml/badge.svg)](https://github.com/Trysac/u723-detekt-concurrency-rules/actions/workflows/ci.yml)

Detekt rule set for structured concurrency in Kotlin: GlobalScope, hardcoded dispatchers, runBlocking and swallowed cancellation

## Problem

Describe in two or three sentences the concrete problem this utility solves, who hits it, and what
they do today without it. Replace this paragraph when the first real feature lands.

## Install

Maven coordinates `io.github.trysac:detekt-concurrency-rules`. Until it is published to Maven Central, build
it from a release tag through JitPack (`https://jitpack.io`), then
declare in `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.trysac:detekt-concurrency-rules:0.1.0")
}
```

Requires Java 21 or newer. No dependencies outside the Kotlin standard library.

## Usage

```kotlin
import io.github.trysac.detekt_concurrency_rules.Text

// normalize trims surrounding whitespace and lower-cases the text.
val name = Text.normalize("  Hello World ") // "hello world"

// Blank input is rejected explicitly instead of returning an empty string.
Text.normalize("   ") // throws BlankInputException ("input is blank")
```

## Documentation

- [Architecture](docs/ARCHITECTURE.md) and [decisions](docs/decisions/)
- [Testing](docs/TESTING.md) and [security](docs/SECURITY.md)
- [Project record](docs/PROJECT.md) and [stack](docs/STACK.md)
- [Changelog](CHANGELOG.md) and [contributing guide](CONTRIBUTING.md)

## How to verify

Run `make ci` from the repository root. It runs the same gate as the factory and CI, and it must pass before a pull request.

## License

[MIT](LICENSE) (c) 2026 Miguel Gomez

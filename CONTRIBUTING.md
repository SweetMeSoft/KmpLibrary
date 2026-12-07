# Contributing Guide

This document defines the workflow, technical requirements, coding conventions, and review standards for contributing to the SweetMeSoft KMP Library workspace.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Ways to Contribute](#ways-to-contribute)
- [Reporting Bugs](#reporting-bugs)
- [Requesting Features](#requesting-features)
- [Development Environment](#development-environment)
- [Repository Architecture](#repository-architecture)
- [Development Workflow](#development-workflow)
- [Coding and Architecture Standards](#coding-and-architecture-standards)
- [Documentation Synchronization](#documentation-synchronization)
- [Commit and Pull Request Standards](#commit-and-pull-request-standards)
- [Versioning](#versioning)
- [Contact](#contact)

## Code of Conduct

Contributors are expected to maintain professional, constructive technical communication across issues, code reviews, and discussions. Focus critiques on code, architecture, and user impact. Report unacceptable behavior directly to [team@sweetmesoft.com](mailto:team@sweetmesoft.com).

## Ways to Contribute

- **Bug Reports**: Submit reproducible defects with target platform details, stack traces, and minimal reproduction steps.
- **Feature Proposals**: Propose multiplatform controls, utilities, or architectural improvements that benefit both Android and iOS targets.
- **Code Contributions**: Fix defects, implement approved features, reduce platform boilerplate, or expand unit and UI test coverage.
- **Documentation Updates**: Keep module guides in `docs/`, `README.md` files, and `docs/SKILL.md` aligned with active APIs and catalog versions.

## Reporting Bugs

Search [existing issues](https://github.com/erickvelasco11/KmpLibrary/issues) before opening a new report. Include exact version numbers, affected module (`kmpbase`, `kmpcontrols`, `kmpmaps`, or `kmptestapp`), and platform runtime details.

````markdown
## Summary
Concise description of the defect and affected component.

## Steps to Reproduce
1. Navigate to '...'
2. Invoke '...'
3. Observe failure

## Expected Behavior
What the component or utility should do.

## Actual Behavior
Observed behavior, exception, or rendering defect.

## Environment
- Library version: 2.2.2
- Module: kmpbase | kmpcontrols | kmpmaps | kmptestapp
- Platform: Android | iOS
- OS version: e.g. Android 16 (API 36), iOS 18.2
- Device / Simulator: e.g. Pixel 8, iPhone 16 Simulator
- Kotlin / Compose Multiplatform: 2.5.0 / 1.13.0

## Logs and Screenshots
Paste stack traces, Logcat output, or Xcode console logs here.
````

## Requesting Features

Verify that the capability is not already tracked in [GitHub Issues](https://github.com/erickvelasco11/KmpLibrary/issues). New APIs must work across both Android and iOS unless explicitly scoped to a platform host bridge.

````markdown
## Problem Statement
Describe the limitation or repetitive platform code this feature addresses.

## Proposed API
Describe the expected composable signature, class contract, or `expect`/`actual` boundary.

```kotlin
// Proposed usage example in commonMain
```

## Module Scope and Compatibility
- Target module: `kmpbase`, `kmpcontrols`, or `kmpmaps`
- Breaking API changes: Yes / No
- Required Android permissions or iOS `Info.plist` keys: None / List keys

## Alternatives Considered
Other approaches evaluated and why this design fits the library better.
````

## Development Environment

### Toolchain Requirements

- **JDK**: 21 (configured automatically for the Gradle daemon via `gradle/gradle-daemon-jvm.properties`; Android targets compile to JVM 17 bytecode)
- **Gradle Wrapper**: 9.9.3 (`./gradlew` on macOS/Linux, `.\gradlew.bat` on Windows)
- **Android Studio**: Latest stable release with Android SDK Platform `37.2` (`compileSdk = 37`, `compileSdkMinor = 2`, `minSdk = 24`, `targetSdk = 37`)
- **Xcode**: Required on macOS for compiling and linking iOS targets (`iosArm64`, `iosSimulatorArm64`, deployment target `15.3`) and running `iosApp`

### Local Configuration

Create or verify `local.properties` in the repository root with your local Android SDK path:

```properties
sdk.dir=/path/to/Android/Sdk
```

Never commit `local.properties`, signing keys, or Maven Central credentials to version control. When testing `kmpmaps` on Android inside `kmptestapp`, supply a valid Google Maps API key for `com.google.android.geo.API_KEY`.

## Repository Architecture

```text
KmpLibrary/
├── docs/          - Jekyll documentation site, module manuals, and AI skill reference (SKILL.md)
├── gradle/        - Gradle wrapper, daemon toolchain config, and libs.versions.toml version catalog
├── iosApp/        - Xcode SwiftUI host project embedding the static KmpTestApp framework
├── kmpbase/       - Core screen scaffolds, BaseViewModel, theming, alerts, lists, networking, serializers, and native bridges
├── kmpcontrols/   - Temporal and numeric pickers, calendar/clock modals, OTP/password/search inputs, and haptics
├── kmpmaps/       - Unified MapComponent wrapping Google Maps Compose (Android) and Apple MapKit (iOS)
└── kmptestapp/    - Multiplatform reference application exercising all library modules
```

## Development Workflow

1. Fork the repository and clone your fork locally:

   ```bash
   git clone https://github.com/YOUR_USERNAME/KmpLibrary.git
   cd KmpLibrary
   git remote add upstream https://github.com/erickvelasco11/KmpLibrary.git
   ```

2. Sync `main` with `upstream` and create a topic branch:

   ```bash
   git fetch upstream
   git checkout main
   git merge --ff-only upstream/main
   git checkout -b feat/short-topic-name
   ```

3. Implement changes and exercise new or modified UI behaviors inside `kmptestapp` when applicable.

4. Run the full multiplatform build, unit tests, and Android Lint checks before pushing:

   ```bash
   ./gradlew build
   ```

   To install and verify the showcase application on a connected Android device or emulator:

   ```bash
   ./gradlew :kmptestapp:installDebug
   ```

5. Push your branch and open a Pull Request against `main`.

## Coding and Architecture Standards

### Kotlin and Compose Conventions

- Follow official Kotlin coding style (`kotlin.code.style=official`).
- Use explicit imports rather than wildcard (`*`) imports.
- Place Android-only dependencies (such as `maps-compose`, `play-services-location`, or `androidx-biometric`) strictly in `androidMain.dependencies`, never in `commonMain.dependencies`.
- Expose types referenced in public function or composable signatures as `api(...)` dependencies rather than `implementation(...)`.
- Hoist state in reusable controls: accept immutable state parameters (`value`) and emit updates via callbacks (`onValueChange`, `onSelectedDate`, `onComplete`).
- Keep `modifier: Modifier = Modifier` on public layout and input composables.

```kotlin
package com.sweetmesoft.kmpcontrols.controls

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun PasswordControl(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    colorLight: Color = MaterialTheme.colorScheme.primary,
    colorDark: Color = MaterialTheme.colorScheme.secondary,
    isError: Boolean = false,
    onValueChange: (String) -> Unit
) {
    // Implementation
}
```

### Multiplatform `expect` / `actual` Boundaries

- Keep shared business logic, Compose layouts, and validation helpers in `commonMain`.
- Use `expect`/`actual` declarations only where native OS APIs diverge (such as biometrics, system share sheets, haptics, HTTP engines, image decoding, and native map views).
- Name platform source files `<Name>.android.kt` in `androidMain` and `<Name>.ios.kt` in `iosMain`.

### Error Handling

- Never swallow exceptions silently in empty or log-only `catch` blocks.
- Propagate structured failures to callers (for example via `GenericResponse<T>` / `ErrorResponse` in `NetworkUtils` or explicit coroutine exception resumption in callback bridges) so the UI can report actionable error states.
- Guard optional Android platform permissions safely before invoking hardware services.

### Testing

Place multiplatform unit tests in `commonTest` so logic is verified identically across targets:

```kotlin
package com.sweetmesoft.kmpbase.tools

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UtilsTest {
    @Test
    fun isEmailValidatesStandardAddresses() {
        assertTrue("erick.velasco@sweetmesoft.com".isEmail())
        assertFalse("invalid-email".isEmail())
    }
}
```

## Documentation Synchronization

Every Pull Request that changes build versions, module dependencies, or public APIs must update the corresponding documentation in the same change:

- **Version Catalog Changes (`gradle/libs.versions.toml`)**: Synchronize Kotlin, Compose Multiplatform, AGP, Gradle, SDK levels, iOS target versions, and artifact coordinates across `README.md`, module `README.md` files, `docs/index.md`, `docs/getting-started.md`, `docs/kmpbase.md`, `docs/kmpcontrols.md`, `docs/kmpmaps.md`, and `docs/kmptestapp.md`.
- **Public API Changes**: Update parameter lists, imports, and code snippets in `docs/` and keep `docs/SKILL.md` aligned with active module capabilities.
- **Formatting**: Preserve Jekyll YAML frontmatter headers (`layout`, `title`, `nav_order`) on all pages under `docs/` and keep documentation free of emojis.

## Commit and Pull Request Standards

### Commit Message Format

Follow Conventional Commits with a scope and concise technical bullet points describing the exact components, classes, or flows modified:

```text
<type>(<scope>): <short lowercase summary>
- specific technical change in component or flow
- related build, test, or documentation update
```

Allowed types:
- `feat`: New component, utility, or capability
- `fix`: Bug fix or regression resolution
- `refactor`: Internal code restructuring without behavior change
- `docs`: Documentation or guide updates
- `chore`: Dependency, Gradle, or CI maintenance

Example:

```text
fix(kmpbase): block keyboard input and back navigation in LoadingView
- clear active focus, hide software keyboard, and consume key and pointer events when loading overlay activates
- intercept Android system back presses via internal BackHandler while PopupHandler.isLoading is true
```

### Pull Request Checklist

Include the following details in your Pull Request description:

````markdown
## Summary
Technical summary of what changed and why.

## Affected Modules
- [ ] `kmpbase`
- [ ] `kmpcontrols`
- [ ] `kmpmaps`
- [ ] `kmptestapp`
- [ ] `docs`

## Verification
- [ ] `./gradlew build` passes (Android compilation, iOS klib compilation, metadata, unit tests, and Android Lint)
- [ ] Verified behavior on Android (`kmptestapp`)
- [ ] Verified behavior on iOS (`iosApp`), or noted if untested on macOS
- [ ] Updated `docs/`, `docs/SKILL.md`, and module `README.md` files for any API or version changes
````

## Versioning

Published artifacts (`com.sweetmesoft.kmpbase:kmpbase`, `com.sweetmesoft.kmpcontrols:kmpcontrols`, and `com.sweetmesoft.kmpmaps:kmpmaps`) share a unified release version (`sweetmesoft` in `gradle/libs.versions.toml`) following [Semantic Versioning](https://semver.org/):

- **MAJOR (`X.0.0`)**: Breaking changes to public composables, ViewModels, or utility signatures.
- **MINOR (`0.X.0`)**: Backwards-compatible components, parameters with default values, or platform utilities.
- **PATCH (`0.0.X`)**: Backwards-compatible bug fixes, Lint fixes, and internal improvements.

## Contact

- Issues and feature discussions: [GitHub Issues](https://github.com/erickvelasco11/KmpLibrary/issues)
- Maintainer contact: [team@sweetmesoft.com](mailto:team@sweetmesoft.com)

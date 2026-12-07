[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![Android](https://img.shields.io/badge/Android-SDK_24%2B-3DDC84.svg)](https://developer.android.com)
[![iOS](https://img.shields.io/badge/iOS-15.3%2B-000000.svg)](https://developer.apple.com/ios/)
[![Maven Central](https://img.shields.io/badge/Maven_Central-com.sweetmesoft.kmpcontrols:kmpcontrols:2.2.2-C71A36.svg)](https://central.sonatype.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

# KmpControls

## Table of Contents

- [Project Summary](#project-summary)
- [Functionalities](#functionalities)
- [Libraries and Dependencies](#libraries-and-dependencies)
- [Core Implementation](#core-implementation)
- [Versions](#versions)
- [Folder Structure](#folder-structure)
- [Design Patterns Implemented](#design-patterns-implemented)
- [Configurations](#configurations)
- [Integrations](#integrations)

## Project Summary

`kmpcontrols` (`com.sweetmesoft.kmpcontrols:kmpcontrols`) is the specialized form input, modal picker, and haptic feedback module of the SweetMeSoft KMP Library. Built on Compose Multiplatform and `kmpbase`, it provides Material Design 3 text inputs, verification code widgets, autocomplete selectors, standalone calendar and clock modal dialogs, temporal and calculator-backed pickers, legal disclaimer links, and native haptic feedback across Android and iOS targets.

## Functionalities

- Date, Time, and DateTime Pickers: Provides `DatePicker`, `TimePicker`, and sequential `DateTimePicker` form fields that present modal calendar and clock selection dialogs constrained by configurable minimum and maximum date bounds.
- Calculator-Backed Numeric Picker: Supplies `DoublePicker`, a read-only outlined field that opens the `kmpbase` `CalculatorPopup` dialog and emits evaluated `Double` results.
- Standalone Calendar and Clock Dialogs: Exposes `CalendarDialog` (month matrix navigation with quick year-grid switching and min/max date range enforcement) and `ClockDialog` (interactive 24-hour dual-ring radial dial for hour and minute selection with drag gesture tracking).
- Authentication and Verification Inputs: Includes `PasswordControl` (masked password input with visibility toggle and error state styling) and `OtpControl` (configurable multi-box OTP/PIN entry supporting optional character masking, active cell highlighting, and completion callbacks).
- Search, Autocomplete, and Clickable Fields: Delivers `SearchControl` (compact query bar with clear button and keyboard search trigger), `AutoCompleteTextField` (text field anchored to a floating suggestion popup), and `ClickableOutlinedTextField` (keyboard-free outlined field routing taps to custom sheets or dialogs).
- Legal Disclaimer Control: Provides `TermsAndConditions` rendering localized acceptance copy with inline clickable links routed to external Terms of Service and Privacy Policy URLs.
- Cross-Platform Haptic Engine: Exposes `Vibrator` to trigger tactile tick pulses during clock dial rotation and interactive gestures on Android and iOS devices.

## Libraries and Dependencies

| Dependency | Scope | Category | Purpose |
|:---|:---|:---|:---|
| `kmpbase` | `commonMain` | Local Module | Supplies `BaseDialog`, `CalculatorPopup`, date formatting utilities, and browser URL launching |
| Compose Multiplatform (`ui`, `foundation`, `material3`, `runtime`, `components-resources`) | `commonMain` | UI Framework | Renders Material Design 3 text fields, canvases, popups, and localized EN/ES/FR string resources |
| Kotlinx DateTime | `commonMain` | Temporal Model | Represents and manipulates `LocalDate`, `LocalTime`, and `LocalDateTime` values across pickers and dialogs |
| Tabler Icons KMP | `commonMain` | Iconography | Supplies vector icons for calendar, clock, password visibility, clear, and search actions |
| AndroidX Activity Compose | `androidMain` | Platform UI | Android activity integration for platform services |

## Core Implementation

`kmpcontrols` implements all visual inputs, radial clock geometry, calendar month matrices, and popup positioning entirely in shared `commonMain` Compose code so form behavior and appearance remain identical on Android and iOS. Temporal pickers compose `ClickableOutlinedTextField` together with `CalendarDialog` and `ClockDialog` modals, converting user interactions into `kotlinx.datetime` types. Tactile feedback is abstracted via `expect object Vibrator` in `commonMain`, delegating to Android's `VibratorManager` / `VibrationEffect` APIs in `androidMain` (compiled to JVM 17 bytecode) and Apple's `UIImpactFeedbackGenerator` in `iosMain` (compiled to `iosArm64` and `iosSimulatorArm64` native binaries). Multiplatform Compose resources (`publicResClass = true`) provide localized labels in English, Spanish, and French.

## Versions

- Artifact Coordinates: `com.sweetmesoft.kmpcontrols:kmpcontrols:2.2.2`
- Kotlin Compiler: 2.5.0
- Compose Multiplatform: 1.13.0
- Android Gradle Plugin: 9.5.3
- Gradle Wrapper: 9.9.3
- Android JVM Bytecode Target: JVM 17
- Android Compile SDK: 37.2
- Android Minimum SDK: 24
- iOS Deployment Target: 15.3 (`iosArm64`, `iosSimulatorArm64`)

## Folder Structure

```text
kmpcontrols
├── build.gradle.kts
└── src
    ├── androidMain/kotlin/com/sweetmesoft/kmpcontrols
    │   └── tools
    │       └── Vibrator.android.kt - Android VibratorManager and VibrationEffect haptic implementation
    ├── commonMain
    │   ├── composeResources        - Localized EN, ES, and FR string resources for labels and actions
    │   └── kotlin/com/sweetmesoft/kmpcontrols
    │       ├── controls            - AutoCompleteTextField, ClickableOutlinedTextField, OtpControl, PasswordControl, SearchControl, TermsAndConditions
    │       ├── dialogs             - CalendarDialog and ClockDialog modal selectors
    │       ├── pickers             - DatePicker, DateTimePicker, DoublePicker, and TimePicker form controls
    │       └── tools               - Common Vibrator expect declaration
    └── iosMain/kotlin/com/sweetmesoft/kmpcontrols
        └── tools
            └── Vibrator.ios.kt     - iOS UIImpactFeedbackGenerator haptic implementation
```

## Design Patterns Implemented

- Compound Component Pattern: Assembles read-only outlined fields, action icons, and modal selection dialogs (`DatePicker`, `TimePicker`, `DateTimePicker`, `DoublePicker`) into self-contained form widgets.
- State Hoisting: Accepts immutable values (`value`) and emits user changes through typed callbacks (`onValueChange`, `onSelectedDate`, `onSelectedTime`, `onSelectedDateTime`, `onComplete`) so parent ViewModels retain state authority.
- Expect / Actual Adapter Pattern: Encapsulates Android system vibration services and iOS UIKit haptic generators behind the unified `Vibrator.vibrate()` contract.
- Custom Popup Positioning: Implements `PopupPositionProvider` in `AutoCompleteTextField` to anchor floating suggestion surfaces directly beneath active text inputs.

## Configurations

1. Gradle Dependency: Add `implementation("com.sweetmesoft.kmpcontrols:kmpcontrols:2.2.2")` alongside `com.sweetmesoft.kmpbase:kmpbase:2.2.2` in `commonMain.dependencies`.
2. Android Context Initialization: Call `BaseAndroid.initSweetMeSoft(this)` inside the Android host `MainActivity.onCreate` so `Vibrator` can resolve the system vibration service and `TermsAndConditions` can launch external browser intents.
3. Android Manifest Permission: Declare `<uses-permission android:name="android.permission.VIBRATE" />` in the host `AndroidManifest.xml` to authorize haptic feedback during clock dial interactions.

## Integrations

- Android VibratorManager and Vibrator Services: Dispatches short hardware tick vibrations via `VibrationEffect` on Android API 24 and above.
- Apple UIKit Haptics (`UIImpactFeedbackGenerator`): Triggers tactile feedback pulses on iOS devices.
- Host System Browser (via `kmpbase`): Opens external Privacy Policy and Terms of Service URLs from `TermsAndConditions`.

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![Android](https://img.shields.io/badge/Android-SDK_24%2B-3DDC84.svg)](https://developer.android.com)
[![iOS](https://img.shields.io/badge/iOS-15.3%2B-000000.svg)](https://developer.apple.com/ios/)
[![Maven Central](https://img.shields.io/badge/Maven_Central-com.sweetmesoft.kmpbase:kmpbase:2.2.2-C71A36.svg)](https://central.sonatype.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

# KmpBase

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

`kmpbase` (`com.sweetmesoft.kmpbase:kmpbase`) is the foundational architecture, UI scaffolding, theming, networking, and native utility module of the SweetMeSoft KMP Library. Built for Android and iOS applications running Compose Multiplatform, it standardizes screen containers, AndroidX ViewModel lifecycles, Voyager navigation routing, dynamic Material Design 3 palettes, centralized popup and loading management, local and remote collection views, biometric authentication, media selection, and cross-platform Kotlinx serializers. It serves both as a standalone application foundation and as the core dependency for `kmpcontrols` and `kmpmaps`.

## Functionalities

- Base Screen Scaffolds and Navigation Tabs: Supplies `BaseScreen`, `BaseBottomBarScreen`, `BaseDrawerScreen` (including expandable `BaseTab.subTabs` hierarchies), `BaseBottomSheetScreen`, and `CustomToolbar` with integrated dialog hosts, loading blockers, toolbar action menus, and optional clipped rounded top-corner containers (`roundedCorners`, `cornerRadius`) with toolbar-colored `header` slots (also configurable per tab via `BaseTabOptions`).
- Lifecycle-Aware BaseViewModel: Extends AndroidX `ViewModel` to coordinate Voyager `Navigator` and `BottomSheetNavigator` routing, Moko runtime permission requests, tab and drawer switching, and persistent key-value preferences via `MultiplatformSettings`.
- Pre-Built Application Views: Provides ready-to-mount `SplashContent` and `AboutContent` composables with version metadata and native app store redirection.
- Centralized Popup and Loading Dispatcher: Exposes `PopupHandler` to display alert modals, confirmation prompts, selectable list dialogs, text input prompts, determinate progress bars, and full-screen loading spinners from ViewModels or network calls.
- Local and Remote Lists, Grids, and Dropdowns: Delivers `LocalList`, `LocalGridList`, `LocalGroupedGridList`, `RemoteList`, `RemoteGridList`, and Lottie-animated `EmptyList` placeholders, alongside `SimpleDropDown`, `CommonDropDown`, `LargeDropdownMenu`, `LocalDropDown`, and `RemoteDropDown` selectors.
- Interactive Utility Controls: Includes `ProfilePhoto` (async URL rendering with Kamel plus native camera and gallery selection via `ImagePickerKMP`), `CalculatorPopup` (modal arithmetic evaluator), `SettingsItem` rows, and `MoreControl` overflow action menus.
- Dynamic Material Design 3 Theme System: Generates light and dark tonal color schemes through `CustomTheme` and `MaterialKolor`, ships bundled Nunito typography (`getDefaultTypography`), provides configurable corner geometry presets (`CustomShapes`), and adjusts native status and navigation bar appearance (`Visual`).
- HTTP Networking Client: Standardizes typed `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, JSON string downloads, and binary file streams through `NetworkUtils` with bearer token headers, JSON and form-url-encoded payloads, RFC 7807 `ErrorResponse` wrapping (`GenericResponse<T>`), and automatic progress or loading overlays.
- Native Security and Platform Utilities: Bridges fingerprint, Face ID, and Touch ID verification (`BiometricUtils`), system file sharing (`FileUtils`), native image resizing, rotation, and Base64 encoding (`ImageUtils`), locale currency and angle formatting (`NumberUtils`), date-time arithmetic and localized formatting (`DateUtils`), email/GUID/password/UUID validation (`StringUtils`, `Utils`), and platform inspection (`PlatformUtils`).
- Multiplatform Serializers: Supplies Kotlinx Serialization adapters for `Instant`, `LocalDate`, `LocalDateTime`, epoch-timestamp `LocalDateTime`, `LocalTime`, and `Uuid`.

## Libraries and Dependencies

| Dependency | Scope | Purpose |
|:---|:---|:---|
| Compose Multiplatform (`ui`, `foundation`, `material3`, `runtime`, `components-resources`) | `commonMain` | Declarative UI primitives, Material Design 3 widgets, and public multiplatform resources |
| AndroidX Lifecycle (`lifecycle-viewmodel`, `lifecycle-runtime-compose`) | `commonMain` | ViewModel lifecycle management and coroutine execution scopes |
| Voyager (`navigator`, `tab-navigator`, `bottom-sheet-navigator`, `transitions`) | `commonMain` | Stack navigation, tab routing, and modal bottom sheet navigation |
| Material Kolor | `commonMain` | Dynamic Material Design 3 color scheme generation from seed colors |
| Ktor Client (`core`, `content-negotiation`, `kotlinx-json`, `okhttp`, `darwin`) | `commonMain` / Platform | Multiplatform HTTP client and platform-native transport engines |
| Kotlinx Serialization JSON | `commonMain` | JSON payload serialization and custom temporal/UUID `KSerializer` implementations |
| Kotlinx DateTime | `commonMain` | Cross-platform date, time, and timezone conversions |
| Moko Permissions (`permissions`, `permissions-compose`) | `commonMain` (`api`) | Runtime permission controllers and Compose lifecycle bindings |
| Multiplatform Settings (`multiplatform-settings-no-arg`) | `commonMain` | Zero-configuration persistent key-value storage across Android and iOS |
| Kamel Image (`kamel-image-default`) | `commonMain` | Asynchronous remote image loading and caching in `ProfilePhoto` |
| ImagePickerKMP | `commonMain` | Native camera capture and photo gallery picker in `ProfilePhoto` |
| Compottie | `commonMain` | Lottie JSON animation rendering for `EmptyList` views |
| Tabler Icons KMP | `commonMain` | Vector icons for toolbars, navigation controls, dialogs, and buttons |
| AndroidX Biometric | `androidMain` | Android `BiometricPrompt` fingerprint and biometric authentication |
| AndroidX Activity Compose | `androidMain` | Android activity context integration for system bars and initialization |

## Core Implementation

`kmpbase` compiles shared UI and architectural primitives in `commonMain` and delegates hardware or OS operations through `expect`/`actual` declarations to `androidMain` (JVM 17 bytecode) and `iosMain` (`iosArm64` and `iosSimulatorArm64` Kotlin/Native binaries). Network operations instantiate platform Ktor engines (`OkHttp` on Android, `Darwin` `NSURLSession` on iOS) configured with `ContentNegotiation` and lenient JSON parsing. `BaseViewModel` subclasses AndroidX `ViewModel` while holding references to Voyager navigation controllers and Moko permission handlers. Public Compose resources (`publicResClass = true`) package localized strings in English, Spanish, and French, default drawables, a Lottie empty-state animation, and 16 Nunito font weights directly inside the published artifact.

## Versions

- Artifact Coordinates: `com.sweetmesoft.kmpbase:kmpbase:2.2.2`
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
kmpbase
├── build.gradle.kts
└── src
    ├── androidMain/kotlin/com/sweetmesoft/kmpbase
    │   ├── BaseAndroid.kt       - Android ComponentActivity context holder and initialization entry point
    │   └── tools                - Android actuals for biometrics, currency, FileProvider sharing, Bitmaps, OkHttp, and system bars
    ├── commonMain
    │   ├── composeResources     - Public drawables, Lottie empty.json, Nunito font family, and EN/ES/FR strings
    │   └── kotlin/com/sweetmesoft/kmpbase
    │       ├── base             - BaseScreen, BaseBottomBarScreen, BaseDrawerScreen, BaseBottomSheetScreen, BaseTab, BaseViewModel, CustomToolbar
    │       ├── controls         - CalculatorPopup, LoadingView, MoreControl, ProfilePhoto, SettingsItem
    │       │   ├── alerts       - PopupHandler, BaseDialog, DialogFooter, and internal alert/confirm/list/prompt/progress views
    │       │   ├── commonDropDown - CommonDropDown, LargeDropdownMenu, LocalDropDown, RemoteDropDown, SimpleDropDown
    │       │   └── commonList   - EmptyList, GridBase, LocalList, LocalGridList, LocalGroupedGridList, RemoteList, RemoteGridList
    │       ├── objects          - ApiContentType, ErrorResponse, GenericResponse, IconAction
    │       ├── screens          - SplashContent and AboutContent composables
    │       ├── serializers      - Instant, LocalDate, LocalDateTime, Timestamp, LocalTime, and Uuid serializers
    │       ├── theme            - CustomTheme, Color definitions, and CustomShapes presets
    │       └── tools            - BiometricUtils, DateUtils, FileUtils, ImageUtils, NetworkUtils, NumberUtils, PlatformUtils, StringUtils, Utils, Visual
    └── iosMain/kotlin/com/sweetmesoft/kmpbase
        └── tools                - iOS actuals for LAContext biometrics, NSNumberFormatter, UIActivityViewController, CoreGraphics/UIImage, Darwin Ktor, and UIKit status bars
```

## Design Patterns Implemented

- Model-View-ViewModel (MVVM): Separates screen business logic and permission/navigation orchestration in `BaseViewModel` from stateless or state-hoisted Compose layouts.
- Expect / Actual Bridge Pattern: Binds common platform interfaces (`BiometricUtils`, `FileUtils`, `ImageUtils`, `NetworkUtils`, `NumberUtils`, `PlatformUtils`, `Utils`, `Visual`) to native Android SDK and Apple framework implementations.
- Singleton Overlay Coordinator: Uses `PopupHandler` backed by Compose `mutableStateOf` properties so background tasks and ViewModels can present alerts, prompts, progress indicators, and loading blockers consistently across all base screen wrappers.
- Template Composable Pattern: Encapsulates recurring page chrome, navigation bars, drawers, modal sheets, optional toolbar-colored header areas with rounded clipped surfaces (`BaseScreenContainer`), and alert overlays inside `BaseScreen` variants.
- Generic Adapter / Serializer Pattern: Standardizes HTTP response envelopes through `GenericResponse<T>` / `ErrorResponse` and normalizes multiplatform JSON persistence through custom `KSerializer` objects.

## Configurations

1. Gradle Dependency: Declare `implementation("com.sweetmesoft.kmpbase:kmpbase:2.2.2")` inside `commonMain.dependencies`.
2. Android Context Registration: Subclass `FragmentActivity` in `MainActivity` (required for `AndroidX BiometricPrompt` execution) and invoke `BaseAndroid.initSweetMeSoft(this)` in `onCreate` before `setContent`.
3. Root Theme and Navigation Setup: Wrap the root composable in `CustomTheme`, initialize Voyager `Navigator` (and optionally `BottomSheetNavigator`), and assign `BaseViewModel.navigator` alongside Moko's `PermissionsController` (`BaseViewModel.controller` and `BaseViewModel.factory`) when runtime permissions are used.
4. Platform Permissions and Providers:
   - On Android, declare `INTERNET`, `USE_BIOMETRIC` (when using `BiometricUtils`), camera/media permissions (when using `ProfilePhoto` capture), and a `FileProvider` with authority `${applicationId}.fileprovider` (when using `shareFile`).
   - On iOS, add `NSFaceIDUsageDescription`, `NSCameraUsageDescription`, and `NSPhotoLibraryUsageDescription` keys in `Info.plist` for biometric and media features.

## Integrations

- AndroidX Biometric and Apple LocalAuthentication: Hardware-backed biometric verification on Android and Face ID / Touch ID evaluation on iOS.
- Ktor OkHttp and Darwin Engines: Native HTTP/HTTPS networking and content negotiation across Android and iOS.
- Android FileProvider and iOS UIActivityViewController: Native document and media sharing sheets.
- Native Graphics and Media Pipelines: Android `BitmapFactory`/`Matrix`, iOS `CoreGraphics`/`UIImage`, Kamel remote image loader, ImagePickerKMP camera/gallery workflows, and Compottie Lottie vector rendering.
- System Preferences and App Stores: Android `SharedPreferences`, iOS `NSUserDefaults`, Google Play Store `market://` intents, and Apple App Store links.

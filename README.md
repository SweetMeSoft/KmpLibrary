[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![Android](https://img.shields.io/badge/Android-SDK_24%2B-3DDC84.svg)](https://developer.android.com)
[![iOS](https://img.shields.io/badge/iOS-15.3%2B-000000.svg)](https://developer.apple.com/ios/)
[![Gradle](https://img.shields.io/badge/Gradle-9.9.3-02303A.svg)](https://gradle.org)
[![Maven Central](https://img.shields.io/badge/Maven_Central-2.2.2-C71A36.svg)](https://central.sonatype.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

# SweetMeSoft KMP Library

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

SweetMeSoft KMP Library is a multi-module Kotlin Multiplatform SDK engineered to standardize mobile application development across Android and iOS targets. Organized into three published library artifacts (`kmpbase`, `kmpcontrols`, and `kmpmaps`) alongside a cross-platform reference application (`kmptestapp`), the workspace provides reusable screen scaffolding, lifecycle-bound ViewModels, dynamic Material Design 3 theming, HTTP networking wrappers, biometric and permission bridges, specialized form controls, and unified native map rendering. It targets mobile engineering teams seeking shared UI and business logic without duplicating platform plumbing.

## Functionalities

- Architectural Screen Containers: Provides standard page layouts, bottom tab bar scaffolds, hierarchical side navigation drawers, modal bottom sheet containers, custom top app bars, optional clipped rounded top-corner surfaces with toolbar-colored header slots, and pre-built splash and about views.
- ViewModel and State Coordination: Integrates AndroidX ViewModel lifecycles with Voyager navigation stacks, runtime permission controllers, and persistent key-value preferences.
- Data Lists, Grids, and Selectors: Renders local and HTTP-backed lists, multi-column grids, grouped grids, searchable dropdown menus, profile photo pickers with camera and gallery cropping, settings rows, and a modal calculator popup.
- Global Dialog and Loading Dispatcher: Centralizes alert dialogs, confirmation modals, single-choice list dialogs, text prompt inputs, determinate progress bars, and full-screen loading overlays.
- Form Inputs and Temporal Pickers: Supplies calendar date pickers, analog clock time pickers, sequential date-time pickers, calculator-backed numeric pickers, masked password fields, multi-cell OTP inputs, autocomplete text fields, search bars, read-only clickable fields, and policy link disclaimers.
- Native Map Rendering and Geolocation: Unifies Google Maps on Android and Apple MapKit on iOS behind a single composable supporting markers, info windows, circular geofence overlays, route polylines, one-shot GPS retrieval, distance calculations, and bounding-box zoom fitting.
- Dynamic Material Design 3 Theming: Generates light and dark tonal color palettes from seed brand colors, pairs them with bundled Nunito typography and configurable shape presets, and controls system status and navigation bar appearance.
- Multiplatform Platform Utilities: Abstracts HTTP REST requests and binary downloads, biometric authentication, system share sheets, image resizing and rotation, Base64 conversions, date-time arithmetic, currency and angle formatting, string validation, haptic feedback, and Kotlinx Serialization adapters for dates, timestamps, and UUIDs.
- Reference Showcase Application: Exercises every module capability inside `kmptestapp` across Android and iOS targets.

## Libraries and Dependencies

| Dependency | Module Scope | Category | Purpose |
|:---|:---|:---|:---|
| Compose Multiplatform | All Modules | UI Framework | Shared declarative UI rendering, Material Design 3 components, and multiplatform resources |
| AndroidX Lifecycle ViewModel | `kmpbase`, `kmptestapp` | Architecture | Lifecycle-aware ViewModel state management and coroutine scopes |
| Voyager | `kmpbase`, `kmptestapp` | Navigation | Stack navigation, tab routing, bottom sheet navigation, and screen transitions |
| Material Kolor | `kmpbase` | Theme Engine | Dynamic Material Design 3 tonal palette generation from seed colors |
| Ktor Client | `kmpbase`, `kmptestapp` | Networking | Multiplatform HTTP client using OkHttp on Android and Darwin on iOS |
| Kotlinx Serialization | `kmpbase`, `kmptestapp` | Serialization | Type-safe JSON payload parsing and custom temporal/UUID serializers |
| Kotlinx DateTime | `kmpbase`, `kmpcontrols`, `kmptestapp` | Date and Time | Multiplatform calendar date, wall-clock time, and instant calculations |
| Moko Permissions | `kmpbase`, `kmpmaps`, `kmptestapp` | System Permissions | Unified runtime permission requests across Android and iOS |
| Multiplatform Settings | `kmpbase` | Local Storage | Cross-platform key-value preference persistence via `SharedPreferences` and `NSUserDefaults` |
| Kamel Image | `kmpbase` | Media Loading | Asynchronous remote image fetching and caching for profile avatars |
| ImagePickerKMP / CMP Image Pick N Crop | `kmpbase`, `kmptestapp` | Media Capture | Native camera capture, photo library selection, and image cropping |
| Compottie | `kmpbase` | Vector Animation | Lottie JSON animation playback for empty-state placeholders |
| Tabler Icons KMP | `kmpbase`, `kmpcontrols`, `kmptestapp` | Iconography | Vector icon set used across toolbars, pickers, alerts, and navigation |
| AndroidX Biometric | `kmpbase` (Android) | Security | Fingerprint and biometric prompt authentication on Android devices |
| AndroidX Activity Compose | All Modules (Android) | Platform Bridge | Android `ComponentActivity` and `FragmentActivity` integration with Compose |
| Google Maps Compose | `kmpmaps`, `kmptestapp` (Android) | Maps | Declarative Google Maps SDK wrapper for Android |
| Google Play Services Location | `kmpmaps` (Android) | Geolocation | Fused Location Provider integration for Android GPS coordinates |
| Vanniktech Maven Publish | `kmpbase`, `kmpcontrols`, `kmpmaps` | Distribution | Automated artifact signing and publication to Maven Central |

## Core Implementation

The workspace compiles shared Kotlin source sets (`commonMain`) alongside platform-specific implementations (`androidMain` and `iosMain`) using the Kotlin Multiplatform compiler and the Jetpack Compose compiler plugin. Android library modules publish release AAR variants targeting JVM 17 bytecode, while the Android test application packages an APK/AAB executable. On iOS, Kotlin/Native compiles arm64 device (`iosArm64`) and Apple Silicon simulator (`iosSimulatorArm64`) targets, linking directly against Apple system frameworks (`UIKit`, `Foundation`, `CoreGraphics`, `LocalAuthentication`, `MapKit`, and `CoreLocation`) and embedding a static framework (`KmpTestApp`) into the Xcode host project (`iosApp`). Multiplatform resources (`composeResources`) expose localized strings in English, Spanish, and French, vector animations, drawables, and the Nunito font family publicly across consuming targets.

## Versions

- Library Release Version: 2.2.2
- Kotlin Compiler: 2.5.0
- Compose Multiplatform: 1.13.0
- Android Gradle Plugin: 9.5.3
- Gradle Wrapper: 9.9.3
- Gradle Daemon Toolchain: JDK 21
- Android JVM Bytecode Target: JVM 17
- Android Compile SDK: 37.2
- Android Target SDK: 37
- Android Minimum SDK: 24
- iOS Deployment Target: 15.3 (`iosArm64`, `iosSimulatorArm64`)
- Maven Publish Plugin: 0.37.0

## Folder Structure

```text
.
├── docs                       - Jekyll documentation site, module guides, assets, and AI skill reference
├── gradle                     - Gradle wrapper binaries, daemon JVM toolchain config, and libs.versions.toml catalog
├── iosApp                     - Xcode host project wrapping the static KmpTestApp framework for iOS execution
├── kmpbase                    - Core architecture, screens, lists, dropdowns, alerts, theming, networking, and native utilities
│   └── src
│       ├── androidMain        - Android context initialization, BiometricPrompt, OkHttp, FileProvider, and Bitmap bridges
│       ├── commonMain         - Shared base screens, BaseViewModel, controls, serializers, theme engine, and tools
│       └── iosMain            - iOS LocalAuthentication, Darwin HTTP, UIActivityViewController, and CoreGraphics bridges
├── kmpcontrols                - Specialized form inputs, OTP and password fields, calendar/clock dialogs, pickers, and haptics
│   └── src
│       ├── androidMain        - Android system Vibrator and VibrationEffect implementation
│       ├── commonMain         - Shared input controls, CalendarDialog, ClockDialog, temporal/numeric pickers, and strings
│       └── iosMain            - iOS UIImpactFeedbackGenerator haptic implementation
├── kmpmaps                    - Cross-platform native map component, markers, polylines, circles, and geolocation helpers
│   └── src
│       ├── androidMain        - Google Maps Compose renderer and FusedLocationProviderClient integration
│       ├── commonMain         - Shared MapComponent contract, geographic math utilities, and overlay data models
│       └── iosMain            - Apple MapKit MKMapView UIKitView wrapper, annotation delegates, and CLLocationManager bridge
└── kmptestapp                 - Multiplatform showcase application exercising kmpbase, kmpcontrols, and kmpmaps
    └── src
        ├── androidMain        - Android FragmentActivity bootstrap, manifest declarations, and launcher icons
        ├── commonMain         - Shared App entry point, 13 feature showcase modules, ViewModels, and navigation tabs
        └── iosMain            - iOS ComposeUIViewController entry point
```

## Design Patterns Implemented

- Model-View-ViewModel (MVVM): Decouples UI state holders extending AndroidX `BaseViewModel` from declarative Compose screen layouts.
- Expect / Actual Platform Bridge: Declares multiplatform contracts in `commonMain` (`MapComponent`, `NetworkUtils` engines, `BiometricUtils`, `FileUtils`, `ImageUtils`, `PlatformUtils`, `Visual`, and `Vibrator`) bound to native Android and iOS implementations at compile time.
- Adapter Pattern: Normalizes divergent platform SDKs—such as Google Maps Compose versus Apple `MKMapView`, and Android `BiometricPrompt` versus iOS `LAContext`—behind uniform Kotlin APIs.
- Singleton Coordinator: Centralizes transient UI overlay state inside `PopupHandler` so ViewModels and network utilities can trigger loading blockers, progress bars, and modal prompts without holding view references.
- State Hoisting and Unidirectional Data Flow: Exposes controlled values and event callbacks across input controls, pickers, dropdowns, and dialogs while keeping state ownership in parent composables or ViewModels.
- Template Composition: Standardizes screen chrome (toolbars, drawers, bottom navigation bars, bottom sheets, FABs, and alert hosts) through higher-order composable containers (`BaseScreen`, `BaseDrawerScreen`, `BaseBottomBarScreen`, `BaseBottomSheetScreen`).

## Configurations

1. Repository Resolution: Register `google()` and `mavenCentral()` in `settings.gradle.kts` so Gradle resolves published SweetMeSoft artifacts, Compose Multiplatform, Google Play Services, and Ktor dependencies.
2. Module Dependencies: Add the required artifacts (`com.sweetmesoft.kmpbase:kmpbase`, `com.sweetmesoft.kmpcontrols:kmpcontrols`, `com.sweetmesoft.kmpmaps:kmpmaps`) to `commonMain.dependencies` in the consuming multiplatform module.
3. Android Host Initialization: Subclass `FragmentActivity` in the Android `MainActivity` (required for `BiometricPrompt` compatibility) and invoke `BaseAndroid.initSweetMeSoft(this)` inside `onCreate` prior to `setContent`.
4. Navigation and Theme Wiring: Wrap the root composable in `CustomTheme`, initialize a Voyager `Navigator`, and assign `BaseViewModel.navigator` (plus `bottomSheetNavigator`, `controller`, and `factory` when using bottom sheets or Moko permissions).
5. Platform Manifests and Plists:
   - Configure `com.google.android.geo.API_KEY` and location permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) in `AndroidManifest.xml` when using `kmpmaps`, `VIBRATE` when using `kmpcontrols` haptics, `USE_BIOMETRIC` for biometric prompts, and a `${applicationId}.fileprovider` entry for file sharing.
   - Configure `NSLocationWhenInUseUsageDescription`, `NSFaceIDUsageDescription`, `NSCameraUsageDescription`, and `NSPhotoLibraryUsageDescription` in iOS `Info.plist` according to the features enabled by the host app.
6. Artifact Publication: Configure Maven Central credentials and GPG signing properties via untracked `local.properties` or CI environment variables before running Gradle publish tasks.

## Integrations

- Google Maps SDK for Android and Google Play Services Location: Renders interactive vector maps, markers, circles, and polylines, and acquires fused GPS fixes on Android.
- Apple MapKit and Core Location: Embeds native `MKMapView` canvases, custom annotations, and `CLLocationManager` coordinate acquisition on iOS.
- AndroidX Biometric and Apple LocalAuthentication: Executes hardware-backed fingerprint, Face ID, and Touch ID verification flows.
- Ktor HTTP Engines (OkHttp and Darwin): Executes REST JSON and form-encoded requests as well as binary file downloads over native platform networking stacks.
- Native Media, Sharing, and Store Bridges: Connects to system camera and photo pickers, Android `FileProvider` share intents, iOS `UIActivityViewController` share sheets, device haptic engines, Google Play Store intents, and Apple App Store links.

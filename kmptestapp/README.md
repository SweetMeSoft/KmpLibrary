[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![Android](https://img.shields.io/badge/Android-SDK_24--37-3DDC84.svg)](https://developer.android.com)
[![iOS](https://img.shields.io/badge/iOS-15.3%2B-000000.svg)](https://developer.apple.com/ios/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

# KmpTestApp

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

`kmptestapp` (`com.sweetmesoft.kmptestapp`) is the multiplatform showcase and verification application for the SweetMeSoft KMP Library workspace. Targeting Android and iOS (via the companion `iosApp` Xcode project), it integrates `kmpbase`, `kmpcontrols`, and `kmpmaps` into an interactive catalog of 13 feature modules demonstrating screen layouts (standard, rounded corners, and toolbar headers), navigation scaffolds, Material Design 3 color palettes and components, modal dialogs, temporal and calculator pickers, authentication and OTP controls, biometric prompts, REST HTTP networking, and native map overlays.

## Functionalities

- Splash and Main Catalog Navigation (`SplashScreen`, `MainScreen`): Boots through `SplashContent` into a two-column `LocalGridList` menu routing to 11 interactive feature demonstrations and an `AboutScreen` toolbar action.
- Pickers and Media Capture (`PickersScreen`): Exercises `ProfilePhoto` with camera/gallery selection and cache invalidation, `DatePicker`, `TimePicker`, `DateTimePicker`, `AutoCompleteTextField`, standalone `CalendarDialog` and `ClockDialog` modals, and `CalculatorPopup`.
- Global Alerts and Progress Modals (`DialogsScreen`): Demonstrates `PopupHandler` capabilities including `displayAlert`, `displayConfirm`, `displayPrompt`, `displayList`, full-screen `showLoading`/`hideLoading` overlays, and cancellable determinate progress dialogs (`displayProgress`, `updateProgress`, `hideProgress`).
- Material Design 3 Color Roles (`ColorsScreen`): Displays all 45 generated Material Design 3 `ColorScheme` roles (including surface containers and fixed tonal variants) produced by `CustomTheme` along with their `#AARRGGBB` hexadecimal values.
- Material Design 3 Widget Reference (`MaterialScreen`): Showcases standard Material 3 buttons, FABs, cards, text fields, switches, checkboxes, radio buttons, chips, sliders, progress indicators, tabs, navigation bars, and badges styled under `CustomTheme`.
- Native Map Overlays (`MapScreen`): Renders `MapComponent` with multiple colored `GeoPosition` / `MarkerMap` pins, `CircleMap` radius overlays, a multi-point `RouteMap` polyline, info window alert callbacks, tap-to-add dynamic markers, and long-press marker reset.
- HTTP Networking Sandbox (`NetworkScreen`): Executes live `GET`, `POST` (JSON and form-url-encoded), `PUT`, `PATCH`, and `DELETE` requests through `NetworkUtils` against `jsonplaceholder.typicode.com` and streams formatted responses into a scrollable log console.
- Specialized Input Controls and Biometrics (`ControlsScreen`): Exercises `SearchControl`, `PasswordControl`, 6-digit `OtpControl`, hardware biometric verification (`BiometricUtils.isBiometricAvailable` and `authenticateBiometric`), `ClickableOutlinedTextField`, `MoreControl` overflow menus, and `TermsAndConditions` policy links.
- Screen Layouts Showcase (`LayoutsScreen`): Provides live toggles for `roundedCorners`, `header`, and `cornerRadius` (`16.dp`, `24.dp`, `32.dp`) plus three standalone screens (`StandardLayoutExampleScreen`, `RoundedLayoutExampleScreen`, and `RoundedWithHeaderExampleScreen`) demonstrating standard, rounded, and rounded-with-header `BaseScreen` layouts.
- Navigation Scaffolds (`BottomBarScreen`, `DrawerScreen`, `AboutScreen`): Demonstrates `BaseBottomBarScreen` tab switching (`HomeTab` standard, `FavoritesTab` rounded corners, `SettingsTab` rounded corners with header), `BaseDrawerScreen` with custom header branding, nested expandable `BaseTab.subTabs` groups, and logout actions, plus `AboutContent` store metadata.

## Libraries and Dependencies

| Dependency | Scope | Category | Purpose |
|:---|:---|:---|:---|
| `kmpbase` | `commonMain` | Workspace Module | Base screens, `BaseViewModel`, `CustomTheme`, `PopupHandler`, `LocalGridList`, `ProfilePhoto`, `NetworkUtils`, and `BiometricUtils` |
| `kmpcontrols` | `commonMain` | Workspace Module | Date/time pickers, `CalendarDialog`, `ClockDialog`, `PasswordControl`, `OtpControl`, `SearchControl`, `AutoCompleteTextField`, and `TermsAndConditions` |
| `kmpmaps` | `commonMain` | Workspace Module | `MapComponent`, `GeoPosition`, `MarkerMap`, `CircleMap`, `RouteMap`, and `Coordinates` |
| Compose Multiplatform (`ui`, `foundation`, `material3`, `runtime`, `components-resources`) | `commonMain` | UI Framework | Shared layouts, Material Design 3 catalog widgets, and bundled brand logos/headers |
| Voyager (`navigator`, `tab-navigator`, `bottom-sheet-navigator`, `transitions`) | `commonMain` | Navigation | Root stack `Navigator`, `SlideTransition`, tab routing, and screen transitions |
| AndroidX Lifecycle (`lifecycle-viewmodel`, `lifecycle-runtime-compose`) | `commonMain` | Architecture | ViewModel coroutine scopes and Compose state observation |
| Ktor Client (`core`, `content-negotiation`, `kotlinx-json`, `okhttp`, `darwin`) | `commonMain` / Platform | Networking | Platform HTTP engines powering the `NetworkScreen` REST sandbox |
| Kotlinx Serialization & Kotlinx DateTime | `commonMain` | Data & Time | Serializable request/response DTOs and picker temporal values |
| Moko Permissions (`permissions`, `permissions-compose`) | `commonMain` (`api`) | Permissions | Runtime permission bindings |
| CMP Image Pick N Crop | `commonMain` | Media | Image picking and cropping support |
| Tabler Icons KMP / Compose Icons | `commonMain` | Iconography | Vector icons across showcase menus, tabs, and controls |
| AndroidX Activity Compose | `androidMain` | Android Bootstrap | Mounts `App()` inside `MainActivity` (`FragmentActivity`) |

## Core Implementation

`kmptestapp` houses all 13 feature modules, ViewModels, navigation tabs, and drawable assets inside `commonMain`. `App.kt` wraps the root Voyager `Navigator(SplashScreen())` with `SlideTransition` inside `CustomTheme` (configured with brand seed colors and `CustomShapes.HardSquircle`) and binds `BaseViewModel.navigator`. On Android, `MainActivity` subclasses `FragmentActivity`, invokes `initSweetMeSoft(this@MainActivity)`, and mounts `App()` into an Android application package targeting JVM 17 bytecode. On iOS, Gradle compiles a static framework (`baseName = "KmpTestApp"`, `isStatic = true`) for `iosArm64` and `iosSimulatorArm64`, which `MainViewController.kt` exposes via `ComposeUIViewController` to the `iosApp` SwiftUI host project via `:kmptestapp:embedAndSignAppleFrameworkForXcode`.

## Versions

- Application Version: 2.2.2 (`versionCode = 2`)
- Kotlin Compiler: 2.5.0
- Compose Multiplatform: 1.13.0
- Android Gradle Plugin: 9.5.3
- Gradle Wrapper: 9.9.3
- Android JVM Bytecode Target: JVM 17
- Android Compile SDK: 37.2
- Android Target SDK: 37
- Android Minimum SDK: 24
- iOS Deployment Target: 15.3 (`iosArm64`, `iosSimulatorArm64`)

## Folder Structure

```text
kmptestapp
├── build.gradle.kts
└── src
    ├── androidMain
    │   ├── AndroidManifest.xml      - Android permissions, FragmentActivity entry, and Google Maps API key metadata
    │   ├── kotlin/com/sweetmesoft/kmptestapp
    │   │   └── MainActivity.kt      - Android FragmentActivity bootstrap calling initSweetMeSoft
    │   └── res                      - Adaptive and density-specific launcher mipmap icons
    ├── commonMain
    │   ├── composeResources/drawable - Brand logos and drawer header artwork
    │   └── kotlin/com/sweetmesoft/kmptestapp
    │       ├── App.kt               - Root CustomTheme, Voyager Navigator, and SlideTransition entry composable
    │       ├── components           - DefaultPlaceHolder reusable tab placeholder view
    │       ├── screens
    │       │   ├── about            - AboutScreen wrapping AboutContent
    │       │   ├── bottombar        - BottomBarScreen demonstrating BaseBottomBarScreen
    │       │   ├── colors           - ColorsScreen and ColorsViewModel displaying all 45 Material 3 color roles
    │       │   ├── controls         - ControlsScreen and ControlsViewModel for inputs, OTP, and biometrics
    │       │   ├── dialogs          - DialogsScreen and DialogsViewModel for PopupHandler modals and progress
    │       │   ├── drawer           - DrawerScreen demonstrating BaseDrawerScreen and nested GroupTab subTabs
    │       │   ├── layouts          - LayoutsScreen and standalone examples for roundedCorners, cornerRadius, and header
    │       │   ├── main             - MainScreen and MainViewModel feature catalog grid
    │       │   ├── map              - MapScreen and MapViewModel exercising MapComponent overlays
    │       │   ├── material         - MaterialScreen and MaterialViewModel Material Design 3 widget catalog
    │       │   ├── network          - NetworkScreen and NetworkViewModel live REST HTTP console
    │       │   ├── pickers          - PickersScreen and PickersViewModel for date/time/calculator/photo pickers
    │       │   └── splash           - SplashScreen wrapping SplashContent
    │       └── tabs                 - HomeTab (standard), FavoritesTab (rounded corners), and SettingsTab (rounded + header) BaseTab implementations
    └── iosMain/kotlin/com/sweetmesoft/kmptestapp
        └── MainViewController.kt    - iOS ComposeUIViewController factory consumed by iosApp
```

## Design Patterns Implemented

- Model-View-ViewModel (MVVM): Pairs screen layouts (`NetworkScreen`, `ControlsScreen`, `DialogsScreen`, etc.) with `BaseViewModel` subclasses holding `StateFlow` UI state and coroutine jobs.
- Single-Activity / Single-ViewController Architecture: Hosts the entire multi-screen navigation graph inside one `FragmentActivity` on Android and one `ComposeUIViewController` on iOS using Voyager stack, tab, and drawer containers.
- Unidirectional Data Flow: Propagates user actions from Compose controls into ViewModel methods or state callbacks and renders immutable state snapshots back onto the UI.

## Configurations

1. Android Execution:
   - Configure a valid Google Maps SDK key for `com.google.android.geo.API_KEY` in `src/androidMain/AndroidManifest.xml` (recommended via `local.properties` manifest placeholders).
   - Ensure required Android permissions (`INTERNET`, `VIBRATE`, `USE_BIOMETRIC`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) are declared in `AndroidManifest.xml`.
   - Build and install on a connected device or emulator with `./gradlew :kmptestapp:installDebug`.
2. iOS Execution:
   - Open `iosApp/iosApp.xcodeproj` in Xcode on macOS with an active Apple development team configured in `iosApp/Configuration/Config.xcconfig`.
   - Ensure usage descriptions (`NSFaceIDUsageDescription`, `NSLocationWhenInUseUsageDescription`, `NSCameraUsageDescription`, `NSPhotoLibraryUsageDescription`) are present in `iosApp/iosApp/Info.plist`.
   - Run the `iosApp` scheme targeting an iOS 15.3+ simulator or physical device; Xcode invokes `:kmptestapp:embedAndSignAppleFrameworkForXcode` automatically.

## Integrations

- JSONPlaceholder REST API (`https://jsonplaceholder.typicode.com`): External HTTP test endpoint exercised by `NetworkScreen` across `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` verbs.
- Google Maps SDK for Android and Apple MapKit: Renders native maps, pins, circles, and polylines in `MapScreen`.
- AndroidX Biometric and Apple LocalAuthentication: Evaluates device biometric credentials in `ControlsScreen`.
- Native Camera, Photo Library, and Haptics: Connects `PickersScreen` to platform image pickers and clock dial haptic generators.

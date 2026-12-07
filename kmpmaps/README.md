[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![Android](https://img.shields.io/badge/Android-SDK_24%2B-3DDC84.svg)](https://developer.android.com)
[![iOS](https://img.shields.io/badge/iOS-15.3%2B-000000.svg)](https://developer.apple.com/ios/)
[![Maven Central](https://img.shields.io/badge/Maven_Central-com.sweetmesoft.kmpmaps:kmpmaps:2.2.2-C71A36.svg)](https://central.sonatype.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

# KmpMaps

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

`kmpmaps` (`com.sweetmesoft.kmpmaps:kmpmaps`) is the cross-platform mapping and geolocation module of the SweetMeSoft KMP Library. It exposes a unified `MapComponent` composable and common geographic data structures in Compose Multiplatform while delegating rendering and GPS acquisition to native platform SDKs: Google Maps Compose and Google Play Services Location on Android, and Apple MapKit (`MKMapView`) and Core Location (`CLLocationManager`) on iOS.

## Functionalities

- Unified Native Map Canvas (`MapComponent`): Embeds an interactive map surface supporting camera centering, zoom levels, scroll/zoom/rotate gesture toggles, compass display, traffic layers, 3D buildings, points of interest, user location indicators, and tap/long-press coordinate callbacks.
- Customizable Markers and Info Windows (`GeoPosition`, `MarkerMap`): Places geographic pins with visibility controls, custom tint colors, titles, address/snippet callouts, marker click handlers, and info window tap callbacks.
- Route Polyline Overlays (`RouteMap`): Renders multi-point vector paths across the map canvas with configurable stroke color and width.
- Circular Boundary Overlays (`CircleMap`): Draws radius-based circular overlays associated with `GeoPosition` entries using configurable fill color, stroke color, and border width.
- On-Demand Device Geolocation (`getLocation`): Acquires the device's current latitude and longitude asynchronously through a suspending multiplatform API backed by native location providers.
- Spatial Math and Viewport Calculations: Computes Haversine great-circle distances between coordinates (`calculateDistance`), derives map zoom levels from meter radii (`calculateZoomByRadius`), and calculates bounding-box center coordinates and zoom levels for multi-point collections (`calculateZoomAndCenter`).

## Libraries and Dependencies

| Dependency | Scope | Category | Purpose |
|:---|:---|:---|:---|
| `kmpbase` | `commonMain` | Local Module | Supplies Android activity context access (`BaseAndroid`) and degree/radian conversion helpers |
| Compose Multiplatform (`ui`, `foundation`, `material3`, `runtime`) | `commonMain` | UI Framework | Hosts the composable map container, `UIKitView` interop on iOS, and `Color` styling models |
| Google Maps Compose (`maps-compose`) | Android | Map Renderer | Declarative Jetpack Compose bindings for the Google Maps SDK for Android |
| Google Play Services Location (`play-services-location`) | `androidMain` | Geolocation | `FusedLocationProviderClient` integration for Android GPS retrieval |
| Moko Permissions (`permissions`, `permissions-compose`, `permissions-location`) | `commonMain` | System Permissions | Multiplatform location permission integration |
| AndroidX Activity Compose | `androidMain` | Platform Bridge | Android activity integration for Compose views |

## Core Implementation

`kmpmaps` defines `MapComponent`, `getLocation`, spatial math functions, and immutable/data overlay models (`Coordinates`, `GeoPosition`, `MarkerMap`, `CircleMap`, `RouteMap`) inside `commonMain`. On Android (`androidMain`, JVM 17 target), `MapComponent` renders a `GoogleMap` composable with `CameraPositionState`, `Marker`, `Circle`, and `Polyline` elements, while `getLocation` bridges `LocationServices.getFusedLocationProviderClient` via `suspendCancellableCoroutine`. On iOS (`iosMain`, `iosArm64` and `iosSimulatorArm64` targets), `MapComponent` mounts a native `MKMapView` inside Compose Multiplatform's `UIKitView`, bridging annotations (`CustomPointAnnotation`), `MKPolyline` and `MKCircle` renderers through an Objective-C `MKMapViewDelegateProtocol` object, and resolving coordinates via `CLLocationManager` and `CLLocationManagerDelegateProtocol`.

## Versions

- Artifact Coordinates: `com.sweetmesoft.kmpmaps:kmpmaps:2.2.2`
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
kmpmaps
├── build.gradle.kts
└── src
    ├── androidMain
    │   ├── kotlin/com/sweetmesoft/kmpmaps
    │   │   └── MapComponent.android.kt - GoogleMap composable actual, FusedLocationProviderClient getLocation, and LatLng converters
    │   └── res/drawable                - Android marker pin drawable asset
    ├── commonMain/kotlin/com/sweetmesoft/kmpmaps
    │   ├── MapComponent.kt             - MapComponent and getLocation expect declarations plus distance and zoom math utilities
    │   └── controls                    - CircleMap, Coordinates, GeoPosition, MarkerMap, and RouteMap models
    └── iosMain/kotlin/com/sweetmesoft/kmpmaps
        ├── CustomPointAnnotation.kt    - MKPointAnnotation subclass storing pin UIColor metadata
        └── MapComponent.ios.kt         - MKMapView UIKitView actual, MKMapViewDelegateProtocol renderer, gesture handlers, and CLLocationManager actual
```

## Design Patterns Implemented

- Expect / Actual Bridge Pattern: Connects `MapComponent` and `getLocation` in `commonMain` directly to Google Maps / Fused Location on Android and Apple MapKit / Core Location on iOS.
- Adapter Pattern: Translates unified Kotlin overlay descriptors (`GeoPosition`, `MarkerMap`, `CircleMap`, `RouteMap`, `Coordinates`) into Google Maps Compose primitives on Android and `MKAnnotation` / `MKOverlay` objects on iOS.
- Delegate / Callback Coroutine Wrapping: Adapts asynchronous callback APIs (`FusedLocationProviderClient` `LocationCallback` and iOS `CLLocationManagerDelegateProtocol`) into structured Kotlin `suspend` functions using `suspendCancellableCoroutine`.

## Configurations

1. Gradle Dependency: Add `implementation("com.sweetmesoft.kmpmaps:kmpmaps:2.2.2")` alongside `com.sweetmesoft.kmpbase:kmpbase:2.2.2` in `commonMain.dependencies`.
2. Android Context Initialization: Call `BaseAndroid.initSweetMeSoft(this)` in `MainActivity.onCreate` so `getLocation` can access the host Android `Context`.
3. Android Google Maps and Location Setup:
   - Register `<meta-data android:name="com.google.android.geo.API_KEY" android:value="..." />` inside the `<application>` block of `AndroidManifest.xml` (injected via `local.properties` or Gradle manifest placeholders).
   - Declare `<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />` and `<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />` in `AndroidManifest.xml` and grant runtime location permission prior to enabling `locationEnabled` or calling `getLocation`.
4. iOS Info.plist Setup: Add `NSLocationWhenInUseUsageDescription` (and `NSLocationAlwaysAndWhenInUseUsageDescription` if applicable) to `Info.plist` so Core Location can prompt for user authorization.

## Integrations

- Google Maps SDK for Android (`maps-compose`): Hardware-accelerated map tiles, camera animations, markers, info windows, polylines, and circles on Android.
- Google Play Services Location: Fused GPS, Wi-Fi, and cellular coordinate resolution on Android devices.
- Apple MapKit (`MKMapView`): Native vector map rendering, `MKPinAnnotationView` markers, `MKPolylineRenderer` routes, and `MKCircleRenderer` overlays on iOS.
- Apple Core Location (`CLLocationManager`): Native authorization management and GPS fix acquisition on iOS.

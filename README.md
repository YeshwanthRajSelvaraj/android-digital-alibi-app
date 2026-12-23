# Digital Alibi

Correlate image timestamps and location metadata with an investigation window and document the resulting evidence trail.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/digital-alibi-android-app/releases/tag/debug-1) &middot; [Build instructions](#build-and-install) &middot; [End-to-end verification](#end-to-end-verification)

## End-to-End Architecture

EXIF is metadata embedded in image files. A digest helps detect byte changes. Neither establishes who captured a file or where its owner was.

```mermaid
flowchart TD
    A["Demo or selected media"] -->|User Input / Trigger| B["ExifMetadataExtractor and integrity checks"]
    B -->|Validation & Processing| C["CrimeSceneMatcher and Room"]
    C -->|Persistence / System Output| D["Timeline and report export"]
    classDef input fill:#dbeafe,stroke:#2563eb,color:#172554
    classDef core fill:#f1f5f9,stroke:#475569,color:#0f172a
    classDef result fill:#ccfbf1,stroke:#0f766e,color:#134e4a
    class A input
    class B,C core
    class D result
```

## Annotated UI Walkthrough

Each numbered red circle highlights the interactive component and its role in the end-to-end flow.
| Annotated Screen | Result State |
|---|---|
| ![digital_alibi annotated](docs/digital_alibi-annotated.png) | ![digital_alibi result](docs/digital_alibi-result.png) |

| Step | Component | Behavior |
|---|---|---|
| **1** | Load Demo Evidence | Populates synthetic EXIF metadata and SHA-256 digests for timeline matching. |
| **2** | Forensic Timeline | Correlates image timestamps, GPS coordinates, and integrity hashes. |


## Build and install

Use JDK 21, Android Studio and an Android SDK. Install the SDK platform listed below, accept its licenses and set ANDROID_HOME. Gradle downloads dependencies on the first build. No API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| app | `com.digitalalibi.chronologer` | 26 | 34 | [Kotlin](app/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/digital-alibi-android-app.git
cd digital-alibi-android-app
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows use `gradlew.bat` instead of `./gradlew`. Connect one test device or boot an emulator before running adb. Locally generated debug keys can differ from the release key. Uninstalling a mismatched build removes its local data.

## End-to-End Verification

Load demo evidence, set a time and location window, review an individual match and export a report. Repeat with missing GPS data. Record unknowns separately from mismatches.

### Verification Checklist

Record the Android API level, granted permissions, test inputs, expected result, and observed result. Repeat after restarting the activity to confirm state persistence. Distinguish a denied permission or unavailable sensor from a logic error. Gradle reports `NO-SOURCE` when a module has no unit tests.

Debug builds are provided for local testing and verification.

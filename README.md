# Digital Alibi

Correlate image timestamps and location metadata with an investigation window and document the resulting evidence trail.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/android-digital-alibi-app/releases/tag/debug-1) &middot; [Architecture](#end-to-end-architecture) &middot; [Tech stack](#tech-stack) &middot; [Build and install](#build-and-install)

## End-to-End Architecture

EXIF is metadata embedded in image files. A digest helps detect byte changes. Neither establishes who captured a file or where its owner was.

```mermaid
flowchart LR
    subgraph In["Evidence Ingestion"]
        Demo["Demo / Media Picker"]
        Exif["ExifMetadataExtractor"]
        Hash["SHA-256 Integrity Digest"]
    end
    subgraph Core["Correlation Engine"]
        Match["CrimeSceneMatcher"]
        Room["Room Forensic Database"]
    end
    subgraph Out["Audit Output"]
        TL["Evidence Timeline UI"]
        Exp["Forensic Report Export"]
    end
    Demo --> Exif --> Match
    Demo --> Hash --> Match
    Match --> Room --> TL --> Exp
```

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin + Java |
| **UI Framework** | Material Components + ViewBinding |
| **Core APIs & Libraries** | Room Persistence, ExifInterface Metadata Extractor, SHA-256 Digest, Report Export |
| **Build System** | Gradle Kotlin DSL + JDK 21 |

## Annotated UI Walkthrough

Each numbered red circle highlights the interactive component and its role in the end-to-end flow.
| Annotated Screen | Result State |
|---|---|
| ![digital_alibi annotated](docs/digital_alibi-annotated.png) | ![digital_alibi result](docs/digital_alibi-result.png) |

| Step | Component | Behavior |
|---|---|---|
| **1** | Load Demo Evidence | Populates synthetic EXIF metadata and SHA-256 digests for timeline matching. |
| **2** | Forensic Timeline | Correlates image timestamps, GPS coordinates, and integrity hashes. |


## Build and Install

Use **JDK 21**, Android Studio, and an Android SDK with the target platform installed. Gradle downloads dependencies automatically on the first build, and no API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| `app` | `com.digitalalibi.chronologer` | 26 | 34 | [Kotlin](app/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/android-digital-alibi-app.git
cd android-digital-alibi-app
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Connect a physical device or boot an emulator before running `adb`.

## End-to-End Verification

Load demo evidence, set a time and location window, review an individual match and export a report. Repeat with missing GPS data. Record unknowns separately from mismatches.

### Verification Checklist

- Record the Android API level, granted runtime permissions, test inputs, expected outcome, and observed behavior.
- Restart the activity or process to confirm state persistence where applicable.
- Distinguish denied permissions or unavailable emulator sensors from application logic errors.

Debug builds are provided for local testing and verification.

---

If you find this project useful, please consider giving it a ⭐ star!

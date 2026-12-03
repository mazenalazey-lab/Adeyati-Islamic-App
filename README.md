# أدعيتي | Adeyati

An Arabic-first Quran and supplications Android application built with Kotlin and Jetpack Compose. The visual direction follows the supplied dark teal and gold reference designs.

## Current modules

- Quran index and 604-page reader
- Uthmani Quran text and ayah references
- Quranic supplications
- Prophets' supplications
- Supplication categories
- Search and favorites
- Reading position persistence
- Arabic RTL interface

## Project structure

```text
app/src/main/java/com/example/
  data/       Models, repository, preferences, favorites
  ui/         Compose screens and navigation
  ui/theme/   Adeyati color system and theme
app/src/main/assets/
  quran.json
  quran-uthmani.xml
  quran-source.json
  duas/
```

## Build with GitHub Actions

The repository workflow is `.github/workflows/android-ci.yml`. On pushes to `main`, pull requests, version tags (`v*`), or manual dispatch, it validates bundled assets offline, runs unit tests, builds a debug APK, and uploads the APK as a workflow artifact for 14 days. When a `v*` tag is pushed from the owner's Termux workflow, the same workflow also attaches the debug APK to that GitHub Release.

The workflow uses JDK 17 and Gradle 9.3.1. No local APK is included in this source package.

## Local development

1. Open the project root in Android Studio.
2. Use JDK 17 and allow Gradle sync to complete.
3. Run the `app` configuration on an emulator or Android device.

## Asset validation

Run the offline integrity checks from the project root:

```bash
python3 validation/validate_quran.py
python3 validation/validate_categories.py
python3 validation/validate_quranic_duas.py
python3 validation/validate_prophets_duas.py
python3 scripts/validate_assets.py
```

It checks all 114 surahs, 6,236 ayahs, exact Uthmani text parity with the included XML, coverage of all 604 page numbers, dua-category references, and all 60,057 Tajweed spans against their target ayah text.

## Quran source and license

The Uthmani Quran text is from Tanzil Project, *Tanzil Quran Text (Uthmani), Version 1.1*, licensed under CC BY 3.0. The original XML is retained unchanged. See [TANZIL_ATTRIBUTION.md](TANZIL_ATTRIBUTION.md) and https://tanzil.net/download/.

## Publishing workflow

Source changes, tags, and version approval remain under the project owner's control in Termux. GitHub Actions never pushes source changes or creates a version tag; it only builds and tests the source already pushed by the owner, then attaches the APK to a Release when the owner pushes a `v*` tag.

## Tajweed data source and license

Character-level Hafs annotations are derived from Collin Fair's `cpfair/quran-tajweed` dataset under CC BY 4.0. The bundled offsets are normalized for this app's separate-basmalah data model and checked against every ayah in the bundled Tanzil Uthmani 1.1 text. See [TAJWEED_ATTRIBUTION.md](TAJWEED_ATTRIBUTION.md) for provenance, coordinate adjustment, and attribution details.

The color layer is a reading aid. It does not listen to or validate a user's recitation and should not be treated as a substitute for learning from a qualified teacher.

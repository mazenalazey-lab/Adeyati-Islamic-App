# Adeyati project handoff

This package is intended to be uploaded by the project owner from Termux to the GitHub repository. The assistant has not pushed or changed any GitHub repository.

## Build pipeline
On push to `main`, pull request to `main`, tag `v*`, or manual workflow dispatch, `.github/workflows/android-ci.yml` runs offline data validators, Android unit tests, and `assembleDebug`. The resulting APK is uploaded as a workflow artifact. Tag builds also create a GitHub Release containing the debug APK.

## Local verification
Run from the repository root:

```bash
python validation/validate_quran.py
python validation/validate_tajweed.py
python validation/validate_categories.py
python validation/validate_quranic_duas.py
python validation/validate_prophets_duas.py
python scripts/validate_assets.py
```

Android compilation still needs confirmation by the GitHub Actions run. See `FINAL_REPORT.md`.

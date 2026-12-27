# Contributing to Cheese WP

Thank you for your interest in contributing to **Cheese WP**!

## Getting Started

1. Fork the repository and clone your fork locally.
2. Open the project in **Android Studio** (JDK 17 / Gradle 8+ / Android SDK 35).
3. Create a new branch from `main` for your changes:
   ```bash
   git checkout -b feat/your-feature-name
   ```

## Running Tests & Building

Before opening a pull request, make sure unit tests pass and the debug APK builds cleanly:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Commit Messages

This repository follows [Conventional Commits](https://www.conventionalcommits.org/) (e.g., `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `chore:`, `ci:`).

## Pull Requests

- Keep pull requests focused on a single bug fix or feature.
- Fill out the pull request template, including screenshots for UI changes.
- Do **not** manually commit updates to `v1.apk`; it is built and updated automatically by GitHub Actions on `main`.

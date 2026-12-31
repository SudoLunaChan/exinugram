# Building ExInuGram

The normal way to build ExInuGram is GitHub Actions. The phone-sized local environment cannot
reliably build this Android project; use CI as the compile oracle.

## GitHub Actions workflows

| Workflow | Trigger | Purpose |
| --- | --- | --- |
| `.github/workflows/build.yml` | Push/PR to `main`, manual dispatch | Builds a debug APK (default `liteArm64Debug`) and uploads it as an artifact |
| `.github/workflows/release.yml` | `v*` tag, manual dispatch | Builds a release APK and attaches it to a GitHub Release |
| `.github/workflows/upstream-watch.yml` | Weekly/manual | Compares `.github/upstream-commit` with upstream `exteraGram/main` and opens an issue when behind |

Manual builds can select `liteArm64Debug`, `liteArm64Release`, `liteAfatRelease`,
`fullArm64Debug` or `fullArm64Release`.

## CI secrets

Add under `Settings → Secrets and variables → Actions`:

| Secret | Required | Purpose |
| --- | --- | --- |
| `TELEGRAM_APP_ID` | for login-capable APKs | Telegram API ID |
| `TELEGRAM_APP_HASH` | for login-capable APKs | Telegram API hash |
| `MAPS_V2_API` | optional | Google Maps API key |
| `EXINUGRAM_KEYSTORE_BASE64` | optional | Base64-encoded keystore for stable release signing |
| `EXINUGRAM_KEYSTORE_PASSWORD` | with keystore | Keystore password |
| `EXINUGRAM_KEY_ALIAS` | with keystore | Key alias |
| `EXINUGRAM_KEY_PASSWORD` | with keystore | Key password |

`scripts/ci_prepare_build.sh` writes the git-ignored root `API_KEYS` file and the git-ignored
`TMessagesProj/config/exteraGram.jks` keystore from these secrets.

- Without Telegram secrets, the script writes compile-only placeholder credentials and warns that
  the APK cannot log in. This keeps forks and pull requests buildable.
- Without a keystore secret, CI creates an ephemeral keystore, so each run is signed with a
  different key. Provide keystore secrets for stable release updates.
- `release.yml` requires Telegram API secrets before publishing.
- Never commit `API_KEYS`, `*.jks` or signing passwords.

## Local build requirements

On a capable Linux/macOS machine (not the phone environment):

- JDK 21
- Android SDK platform `37.2`, build-tools `36.0.0`, NDK `29.0.14206865` and `27.2.12479018`,
  CMake `4.0.3` (the build accepts `4.0.0+`)
- Python 3.11 (required by the full flavor / exteraGram Python tooling)
- Git submodules initialized:
  ```bash
  git submodule update --init --recursive
  ```
- `API_KEYS` at the repository root. Use `scripts/ci_prepare_build.sh` with the environment
  variables above, or create the ignored file manually.

## Local commands

```bash
# Default debug build
./gradlew :TMessagesProj:assembleLiteArm64Debug --stacktrace

# Other variants
./gradlew :TMessagesProj:assembleLiteArm64Release
./gradlew :TMessagesProj:assembleLiteAfatRelease
./gradlew :TMessagesProj:assembleFullArm64Debug
./gradlew :TMessagesProj:assembleFullArm64Release
```

Outputs are written under `TMessagesProj/build/outputs/apk/` with names such as
`ExInuGram-lite-debug-arm64-v8a-YYYYMMDD.apk`.

## Build notes

- Gradle wrapper: 9.9.2, AGP 9.5.2, Kotlin 2.4.21, compileSdk 37.2, targetSdk 36, minSdk 24.
- `lite` keeps exteraGram's plugin system but excludes the embedded full-plugin runtime; `full`
  also builds the Python SDK and needs Python 3.11.
- `arm64` is the fastest CI target and the default development target; `afat` targets
  `armeabi-v7a` + `arm64-v8a`.
- When CI fails on Java/Kotlin, fix the first compile error and rerun; avoid large speculative
  rewrites.

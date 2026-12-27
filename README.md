<p align="center">
  <img src="TMessagesProj/src/main/res-appicons/mipmap-xxxhdpi/ic_launcher.webp" width="96" alt="ExInuGram">
</p>

<h1 align="center">ExInuGram</h1>

<p align="center">
  A privacy- and security-focused fork of
  <a href="https://github.com/exteraSquad/exteraGram">exteraGram</a> that selectively ports
  features and fixes from <a href="https://github.com/teidesu/inugram">Inugram</a>.
</p>

<p align="center">
  <a href="https://github.com/SudoLunaChan/exinugram/actions/workflows/build.yml"><img src="https://github.com/SudoLunaChan/exinugram/actions/workflows/build.yml/badge.svg" alt="Build APK"></a>
  <img src="https://img.shields.io/badge/Based%20on-exteraGram-blue.svg" alt="Based on exteraGram">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-orange.svg" alt="License"></a>
</p>

## What is ExInuGram?

ExInuGram keeps exteraGram's plugin engine, themes, icon packs and update-friendly codebase, and
adds Inugram's privacy/security ideas in small, reviewable hooks under
`com.exteragram.messenger.exinu`.

The project currently provides:

- **Per-account passcodes** — enter an account's passcode on the lock screen to unlock and switch
  to that account.
- **Hidden accounts** — hidden accounts are omitted from account switchers and startup fallback,
  and are revealed by entering their passcode.
- **Panic code** — a separate lock-screen code that logs out all opted-in accounts and keeps the app
  locked.
- **Hidden settings entry** — remove the passcode page from ExInuGram settings and reopen it with a
  private `https://t.me/exinusettings/<key>` link.
- **ExInuGram branding** — visible name, APK naming, “Based on exteraGram” attribution and fork
  source link.

The port is in progress. See [`port/status.yaml`](port/status.yaml) for an honest, patch-by-patch
ledger of all 526 Inugram patches and [`docs/PORTING.md`](docs/PORTING.md) for the porting process.
Inugram's Rust plugin engine and stock-UI branding are intentionally not ported; ExInuGram uses
exteraGram's Python plugin system.

## Builds

APKs are built in GitHub Actions:

- Every push to `main` and pull request runs the **Build APK** workflow and uploads an APK artifact.
- Pushing a `v*` tag (or running **Release APK** manually) creates a GitHub Release with APKs.
- The **Upstream Watch** workflow checks weekly for new exteraGram commits and opens an issue when
  the fork is behind upstream.

To build a **working Telegram client**, add these repository secrets under
`Settings → Secrets and variables → Actions`:

| Secret | Required | Purpose |
| --- | --- | --- |
| `TELEGRAM_APP_ID` | yes | Telegram API ID from <https://core.telegram.org/api/obtaining_api_id> |
| `TELEGRAM_APP_HASH` | yes | Telegram API hash from the same page |
| `MAPS_V2_API` | optional | Google Maps API key |
| `EXINUGRAM_KEYSTORE_BASE64` | optional | Base64-encoded keystore for stable release signing |
| `EXINUGRAM_KEYSTORE_PASSWORD` | with keystore | Keystore password |
| `EXINUGRAM_KEY_ALIAS` | with keystore | Key alias |
| `EXINUGRAM_KEY_PASSWORD` | with keystore | Key password |

Without Telegram secrets the build still succeeds for compile checks, but the resulting APK uses
placeholder API credentials and cannot log in. Without a keystore secret, CI generates a temporary
debug keystore, so each run is signed with a different key.

See [`docs/BUILDING.md`](docs/BUILDING.md) for local builds and variant names.

## Repository layout

| Path | Purpose |
| --- | --- |
| `TMessagesProj/src/main/java/com/exteragram/messenger/exinu/` | ExInuGram-only Kotlin logic and settings UI |
| `docs/` | Build, architecture, upstream-update and porting guides |
| `port/status.yaml` | Ledger mapping all Inugram series patches to their ExInuGram status |
| `scripts/port_ledger.py` | Validate, report and sync the port ledger |
| `scripts/ci_prepare_build.sh` | Prepare `API_KEYS` and signing keystore in CI |
| `third_party/inugram/` | Read-only Inugram reference snapshot (MIT, native engine excluded) |
| `.github/workflows/` | Build, release and upstream-watch automation |

## Maintainers and AI agents

Start with [`AGENTS.md`](AGENTS.md). `CLAUDE.md` and `GEMINI.md` point there as well. The rules cover
licensing/attribution, upstream rebases, hook style, hidden-account invariants, CI and the
ledger-driven porting workflow.

## Credits and license

ExInuGram is based on [exteraGram](https://github.com/exteraSquad/exteraGram), which is based on
[Telegram for Android](https://github.com/DrKLO/Telegram). Ported privacy and passcode ideas come
from [Inugram](https://github.com/teidesu/inugram) by alina sireneva (MIT). The reference snapshot
and its license are kept in [`third_party/inugram/`](third_party/inugram/).

ExInuGram is distributed under the GNU GPL v3 or later, with exteraGram's
[additional terms](ADDITIONAL_TERMS.md). ExInuGram is not exteraGram and is not endorsed by the
exteraGram authors. Modified builds keep the “Based on exteraGram” notice linking to upstream.

elinchan3.t.me

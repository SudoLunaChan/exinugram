# ExInuGram agent guide

This file is the operating manual for humans and AI agents maintaining ExInuGram. Read it before
changing code, workflows, branding or the port ledger.

## Project identity and hard constraints

- ExInuGram is a real GitHub fork of `exteraSquad/exteraGram` (do not detach it from upstream).
- Keep upstream updates easy: prefer small hooks at stock call sites and keep feature logic under
  `TMessagesProj/src/main/java/com/exteragram/messenger/exinu/`.
- Do not replace exteraGram's plugin engine with Inugram's Rust/QuickJS engine. ExInuGram keeps
  exteraGram plugins, themes, icon packs and settings infrastructure.
- Do not present ExInuGram as exteraGram or imply endorsement by exteraGram authors.
- `ADDITIONAL_TERMS.md` requires modified UI to show **“Based on exteraGram”** with a link to
  <https://github.com/exteraSquad/exteraGram> where the app shows its name/version. The source-code
  link must point to <https://github.com/SudoLunaChan/exinugram>. Keep existing exteraGram headers
  and attribution comments.
- Inugram is MIT (`Copyright 2026 alina sireneva`). Every file adapted from Inugram must keep an
  attribution comment naming Inugram and its MIT copyright. Keep
  `third_party/inugram/LICENSE` with the reference snapshot.
- Never commit `API_KEYS`, keystores (`*.jks`), Telegram API credentials or signing secrets.
- ExInuGram namespace is `com.exteragram.messenger.exinu.*`. Fork-only SharedPreferences files use
  the `exinu_` prefix; stock preference keys and stock tables must not be repurposed.

## Repository map

| Path | Role |
| --- | --- |
| `TMessagesProj/src/main/java/com/exteragram/messenger/exinu/` | Fork-only Kotlin code |
| `.../exinu/security/PasscodeHelper.kt` | Per-account passcodes, panic code, hidden accounts, deep links |
| `.../exinu/security/SecretHash.kt` | Salted SHA-256 for fork-local secrets |
| `.../exinu/ExInuHooks.kt` | Small `@JvmStatic` entry points called from stock Java/Kotlin |
| `.../exinu/preferences/` | ExInuGram settings screens built on `BasePreferencesActivity` |
| `TMessagesProj/src/main/res/values/exinu.xml` | Fork strings (prefix `Exinu`) |
| `port/status.yaml` | Ledger for all Inugram series patches |
| `scripts/port_ledger.py` | Ledger validation, report and sync tool (stdlib only) |
| `third_party/inugram/` | Read-only snapshot of Inugram patches, series and reference sources |
| `docs/` | Architecture, build, upstream and porting documentation |
| `.github/workflows/` | Build, release and upstream-watch automation |

`third_party/inugram/` is a reference snapshot, not compiled code. Never edit it by hand except
replacing it with a newer Inugram snapshot, and then run `python3 scripts/port_ledger.py sync`.

## Current security model and invariants

Source of truth: `security/PasscodeHelper.kt` and `security/SecretHash.kt`.

- Secrets are stored as salted SHA-256 in SharedPreferences file `exinu_passcode`, never in
  exteraGram settings backups.
- Stock passcode must be set before per-account passcodes, hidden accounts or the panic code can be
  used. Disabling the stock passcode calls `PasscodeHelper.clearAll()`.
- `PasscodeHelper.isAccountHidden(account)` must be the single hidden-account predicate used by UI
  and startup code. It currently covers passcode-hidden accounts; when Inugram paranoia is ported,
  extend this helper rather than scattering extra checks.
- Account filtering is centralized in `AccountsUiHelper.activated()` and also applied in direct
  call sites (`LaunchActivity`, `MessagesController.performLogout`, `AlertsCreator`,
  `UserInfoActivity`, `DialogsActivity`). When adding an account switcher, filter hidden accounts.
- `PasscodeHelper.PANIC_ACCOUNT` (`Int.MAX_VALUE`) stores the panic code in the same prefs file.
  Entering it logs out every activated account allowed to use panic and keeps the app locked.
- `PasscodeHelper.tryHandleDeepLink` opens the passcode page only while unlocked, using
  `https://t.me/exinusettings/<key>` or `tg://exinusettings/<key>`. The key is generated once and
  persisted in `exinu_passcode`.
- Fresh login calls `ExInuHooks.onAuthSuccess(account)` to clear stale per-account security state.
- Lock-screen verification is hooked in both `PasscodeActivity` (passcode management/wallet paths)
  and `PasscodeView` (app lock). Keep both paths consistent.
- Never unlock fingerprint/biometric lock while `SharedConfig.appLocked` is false or hidden accounts
  remain; keep the `!SharedConfig.appLocked` guard in `PasscodeView.checkFingerprint()`.

## Hook and UI conventions

- Keep stock call sites tiny: one guard or call to `ExInuHooks`/`PasscodeHelper`. Put multi-line
  logic in the `exinu` package.
- Java-facing Kotlin methods need `@JvmStatic`. Stock Java code calls the fully qualified class or
  imports it explicitly.
- Stock fields added for fork hooks use the `exinu_` prefix (for example `PasscodeActivity.exinu_account`).
- Settings screens extend `BasePreferencesActivity` and implement `getTitle()`/`fillItems()`. Use
  `uButton`, `uCheck`, `toggleBooleanSettingAndRefresh` and `UItem`; call
  `listView.adapter?.update(true)` for refreshes. Preserve existing enum ordinals by appending new
  entries at the end.
- Strings live in `res/values/exinu.xml` and use the `Exinu` prefix. Reference them with
  `R.string.Exinu...`; do not duplicate stock strings.
- After hiding/unhiding an account, notify every activated account via
  `NotificationCenter.mainUserInfoChanged` so tab/account menus rebuild.
- Visible branding must remain:
  - `exteraAppName` and main preferences title: `ExInuGram`;
  - settings header subtitle: “Based on exteraGram” linking upstream;
  - main preferences source-code row: fork URL;
  - APK output name: `ExInuGram-...`.
- ExteraGram source files are GPLv3 + additional terms. Keep their headers intact when editing.

## Porting Inugram work

1. Pick a patch from `port/status.yaml` (prefer `pending`, highest user/security value).
2. Read `third_party/inugram/patches/<path>` and the helper source it calls under
   `third_party/inugram/src/fork/`.
3. Compare against the current exteraGram implementation; exteraGram may already provide the
   feature or use a different architecture (for example `AccountsUiHelper`, `BasePreferencesActivity`,
   `PluginsController`).
4. Port the behavior, not the literal diff. Reuse exteraGram extension points and keep hooks small.
5. Update the ledger entry with `status`, `target` (ExInuGram paths touched) and `notes`. Use:
   - `ported`: behavior implemented and wired;
   - `partial`: subset implemented, list remaining gaps in `notes`;
   - `adapted`: equivalent goal with intentional architecture/branding differences;
   - `upstream`: exteraGram or Telegram already supplies it;
   - `skipped`: intentionally not porting (document why, e.g. Inugram plugin engine);
   - `pending`: not evaluated/implemented yet.
6. Run `python3 scripts/port_ledger.py validate` and `python3 scripts/port_ledger.py report`.
7. Do not mark something `ported` unless the hook path is actually present in ExInuGram source.

Useful commands:

```bash
python3 scripts/port_ledger.py validate
python3 scripts/port_ledger.py report
python3 scripts/port_ledger.py triage --priority security
python3 scripts/port_ledger.py triage --status pending --category feature
python3 scripts/port_ledger.py show feature/passcode.patch
python3 scripts/port_ledger.py sync   # after refreshing third_party/inugram
```

Inugram's `UPSTREAM_AGENTS.md` in `third_party/inugram/UPSTREAM_AGENTS.md` describes its own
stgit workflow. That workflow does not apply here: ExInuGram is a normal Git fork, not an stgit
patch stack.

## Building and CI

The phone-sized local environment normally cannot build the APK; use GitHub Actions.

- Default compile/build task: `./gradlew :TMessagesProj:assembleLiteArm64Debug`.
- Full flavor also needs Python 3.11 and builds the exteraGram plugin SDK.
- Requirements: JDK 21, Android SDK platform 37.2, build-tools 36.0.0, NDK 29.0.14206865 and
  27.2.12479018, CMake 4.0.3 (satisfies `4.0.0+`),
  and initialized submodules.
- CI uses `.github/workflows/build.yml` (push/PR/dispatch), `release.yml` (`v*` tags or dispatch)
  and `upstream-watch.yml` (weekly/manual).
- `scripts/ci_prepare_build.sh` writes ignored `API_KEYS` and `TMessagesProj/config/exteraGram.jks`
  from GitHub secrets. If Telegram secrets are missing, it writes placeholder compile credentials
  and warns that the APK cannot log in.
- Do not add `--no-daemon` or parallel heavy local builds on the phone. For docs-only changes no
  build is needed.
- When touching Java/Kotlin, expect CI to be the compile oracle. Read the first compile error,
  patch narrowly, and run the workflow again.

## Updating from upstream exteraGram

See `docs/UPSTREAM.md`. Short version:

```bash
git fetch upstream
git switch main
git merge upstream/main   # or rebase only if the user asks
```

Resolve conflicts by preserving ExInuGram hooks, then verify branding files (`values/extera.xml`,
`HeaderSettingsCell.java`, `MainPreferencesActivity.kt`, `TMessagesProj/build.gradle`) and re-run
`python3 scripts/port_ledger.py validate`. Update `.github/upstream-commit` to the merged upstream
commit after a successful sync. Never force-push `main` without explicit permission.

## Updating the Inugram reference snapshot

Replace `third_party/inugram/` contents (excluding `.git` and `src/native/`) from the chosen
Inugram commit, write the full commit hash into `third_party/inugram/REVISION`, then run
`python3 scripts/port_ledger.py sync`. New patches are added as `pending`; manual statuses/targets
are preserved. Never silently delete ledger entries.

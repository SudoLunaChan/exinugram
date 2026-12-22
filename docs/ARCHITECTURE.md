# Architecture

ExInuGram is a real fork of [exteraGram](https://github.com/exteraSquad/exteraGram). It keeps
exteraGram's application architecture, plugin engine, themes, settings infrastructure and build
system, and adds fork-only privacy features in a dedicated package with minimal hooks at stock call
sites.

## Source layout

| Path | Purpose |
| --- | --- |
| `TMessagesProj/src/main/java/com/exteragram/messenger/exinu/` | Fork-only Kotlin code |
| `.../exinu/security/PasscodeHelper.kt` | Per-account passcodes, panic code, hidden accounts, settings deep links |
| `.../exinu/security/SecretHash.kt` | Salted SHA-256 storage for fork-local secrets |
| `.../exinu/ExInuHooks.kt` | Small `@JvmStatic` entry points called by stock Java/Kotlin hooks |
| `.../exinu/preferences/` | ExInuGram settings screens on top of `BasePreferencesActivity` |
| `TMessagesProj/src/main/res/values/exinu.xml` | Fork strings (prefix `Exinu`) and attribution string |
| `port/status.yaml` | Ledger mapping every Inugram series patch to ExInuGram status |
| `third_party/inugram/` | Read-only MIT reference snapshot (no `src/native`) |

Fork code is kept in `com.exteragram.messenger.exinu.*`. Fork-only SharedPreferences files use the
`exinu_` prefix; existing stock preference keys and tables are never repurposed. Strings use the
`Exinu` prefix.

## Hook points

Only small guards or calls are added to stock code:

| Stock file | Hook |
| --- | --- |
| `PasscodeActivity.java` | `exinu_account` target field, setup submit, verification, `clearAll()` when stock passcode is disabled |
| `PasscodeView.java` | lock-screen verification and fingerprint guard while not locked |
| `LaunchActivity.java` | skip hidden accounts at startup, lock when only hidden accounts remain, deep-link handling |
| `LoginActivity.java` | clear per-account security state on fresh login |
| `MessagesController.java` | clear per-account security state on logout, skip hidden accounts when picking next account, lock if hidden accounts remain |
| `AccountsUiHelper.kt` | central hidden-account filter for account menus/switchers |
| `AlertsCreator.java`, `DialogsActivity.java`, `UserInfoActivity.java` | direct account selection paths filter hidden accounts |
| `GeneralPreferencesActivity.kt` | append `PASSCODE_SETTINGS` item, hidden when settings page is private |
| `HeaderSettingsCell.java`, `MainPreferencesActivity.kt` | required attribution and fork source link |

When adding a new account switcher, route it through `AccountsUiHelper.activated()` or apply
`PasscodeHelper.isAccountHidden(account)` explicitly.

## Security model

Source of truth: `PasscodeHelper.kt` and `SecretHash.kt`.

- Secrets are stored as salted SHA-256 in SharedPreferences file `exinu_passcode`. They are never
  written to exteraGram settings backups.
- Stock passcode must be configured first. Per-account passcodes, hidden accounts and the panic
  code are unavailable without it. Disabling the stock passcode calls `PasscodeHelper.clearAll()`.
- `PasscodeHelper.check(activity, passcode)`:
  1. Checks the panic code first. On a match it logs out every activated account that has not
     opted out (`allowPanic<account>`, default `true`) and returns `false` so the app stays locked.
  2. When called from `LaunchActivity`, checks per-account passcodes; a match switches to that
     account and unlocks.
  3. Falls back to `SharedConfig.checkPasscode(passcode)`.
- `PasscodeHelper.isAccountHidden(account)` is the single hidden-account predicate. Currently it
  reflects passcode-hidden accounts; if Inugram paranoia is ported later, extend this helper rather
  than scattering checks.
- Hidden accounts are omitted from startup fallback, account menus, direct switchers and logout
  fallback. If no visible account remains, `lockIfHiddenAccountsLeft()` locks the app and
  `LaunchActivity` shows the lock screen.
- Panic code is stored under `PasscodeHelper.PANIC_ACCOUNT` (`Int.MAX_VALUE`) in the same prefs
  file.
- Hidden settings page uses a one-time generated key persisted as `settingsHash`. The deep link is
  `https://t.me/exinusettings/<key>` or `tg://exinusettings/<key>` and only opens while unlocked
  via `ExInuHooks.handleIntent`.
- Lock-screen verification is hooked in both `PasscodeActivity` and `PasscodeView`; keep both paths
  consistent.

## Settings UI and branding

Settings screens extend exteraGram's `BasePreferencesActivity`, use `UniversalAdapter`/`UItem`
helpers (`uButton`, `uCheck`, `toggleBooleanSettingAndRefresh`), and refresh with
`listView.adapter?.update(true)`. Existing enum ordinals in `GeneralPreferencesActivity` must not
be reordered; fork entries are appended.

Visible branding:

- App name and preferences title: `ExInuGram` (all locale `extera.xml` preferences strings).
- Settings header subtitle: “Based on exteraGram”, clicking opens upstream exteraGram.
- Source-code link: `https://github.com/SudoLunaChan/exinugram`.
- APK filename: `ExInuGram-...`.

These satisfy `ADDITIONAL_TERMS.md`; ExInuGram must not present itself as exteraGram or imply
endorsement.

## Intentional non-goals

- Inugram's Rust/QuickJS plugin engine, SDK and stock-UI replacement are not ported. ExInuGram
  keeps exteraGram's Python plugin system (`feature/plugins.patch` is `skipped`).
- The Inugram reference snapshot is not compiled and its build scripts are not used.

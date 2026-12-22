# Porting Inugram features

ExInuGram selectively ports behavior from [Inugram](https://github.com/teidesu/inugram) into
exteraGram's architecture. It does not apply Inugram's patch stack literally and does not import
Inugram's Rust/QuickJS plugin engine, native SDK or stock-UI branding.

## Reference snapshot and licensing

`third_party/inugram/` is a read-only snapshot of Inugram at the commit in
`third_party/inugram/REVISION` (currently `4a379d80cb78e65a090f17e041c540ffe8161b06`):

- `series` — authoritative patch order (526 entries)
- `patches/`, `patches-native/` — reference diffs
- `src/` — reference fork source and resources, excluding `src/native/`
- `LICENSE` — MIT, `Copyright 2026 alina sireneva`

Keep `third_party/inugram/LICENSE`. Every ExInuGram file adapted from Inugram must retain an
attribution comment naming Inugram and its MIT copyright.

## Port ledger

`port/status.yaml` covers every entry in `third_party/inugram/series`. The ledger is maintained
with `scripts/port_ledger.py` (standard library only):

```bash
python3 scripts/port_ledger.py validate
python3 scripts/port_ledger.py report
python3 scripts/port_ledger.py report --markdown
python3 scripts/port_ledger.py triage --priority security --limit 20
python3 scripts/port_ledger.py triage --status pending --category feature
python3 scripts/port_ledger.py show feature/passcode.patch
python3 scripts/port_ledger.py sync
```

Statuses:

| Status | Meaning |
| --- | --- |
| `ported` | Behavior is implemented and wired into ExInuGram |
| `partial` | A useful subset is implemented; remaining gaps are listed in `notes` |
| `adapted` | Equivalent behavior exists with intentional exteraGram/ExInuGram differences |
| `upstream` | exteraGram or stock Telegram already provides it; no port needed |
| `skipped` | Intentionally not ported; reason documented |
| `pending` | Not evaluated or implemented yet |

`validate` fails if the snapshot hash/count or any patch entry is out of sync, if a status is
invalid, or if a triaged entry lacks notes/file paths or references a missing file.

## Porting workflow

1. Pick an entry from `port/status.yaml` (prefer `pending` security/feature patches relevant to
   ExInuGram's goals).
2. Read `third_party/inugram/patches/<patch>` and any helper it references under
   `third_party/inugram/src/fork/`.
3. Compare with current exteraGram code; reuse existing extension points (`AccountsUiHelper`,
   `BasePreferencesActivity`, `PluginsController`) instead of copying Inugram infrastructure.
4. Implement behavior, not the literal diff:
   - put logic under `com.exteragram.messenger.exinu.*`;
   - keep stock hooks to one guard/call via `ExInuHooks`/`PasscodeHelper`;
   - add `@JvmStatic` for Java-facing Kotlin methods;
   - add fork strings to `res/values/exinu.xml` with the `Exinu` prefix;
   - never reuse stock preference keys or stock tables for fork state.
5. Add or update ledger fields:
   - `status`: one of the values above;
   - `target`: stock files containing hooks (or changed for branding/build);
   - `exinu`: fork-only files implementing the feature;
   - `notes`: gaps, differences or rationale (required for non-pending).
6. Run `python3 scripts/port_ledger.py validate` and commit with a focused message.

## Current status and next priorities

Initial snapshot status:

- `feature/passcode.patch` — `partial`: per-account passcodes, panic code, hidden-account filtering,
  startup/login/logout hooks, hidden-settings deep link and settings UI are implemented. Remaining:
  integrate with Inugram paranoia's `hidesOtherAccounts()` when paranoia is ported and audit any
  remaining direct account-switch paths.
- `feature/paranoia.patch` — `pending`: hide chats, hidden-account integration, whitelist, hidden
  settings, notification suppression, disguise icon, folders/stories/stars/wallet hiding. Inugram's
  reference is `third_party/inugram/src/fork/helpers/security/ParanoiaHelper.kt`; `paranoia.patch`
  touches 23 stock files.
- `misc/build-support.patch` — `adapted`: ExInuGram keeps exteraGram's build system and adds
  CI/release workflows and APK naming.
- `misc/branding.patch` — `adapted`: ExInuGram branding with required “Based on exteraGram”
  attribution and fork source link.
- `misc/settings-ui.patch` — `partial`: passcode/panic/hidden-account screens integrated into
  exteraGram preferences; broader settings rewrite not copied.
- `feature/plugins.patch` — `skipped`: ExInuGram keeps exteraGram's Python plugin engine and does
  not embed Inugram's Rust/QuickJS engine.
- Remaining entries — `pending`.

Use `triage --priority security` to list security-relevant candidates. Update statuses honestly;
never mark `ported` unless the hook path is present and expected to compile.

## Refreshing the Inugram snapshot

Replace `third_party/inugram/` with a fresh export of the desired commit, excluding `.git` and
`src/native/`, and update `third_party/inugram/REVISION`. Then:

```bash
python3 scripts/port_ledger.py sync
python3 scripts/port_ledger.py validate
git diff port/status.yaml
```

`sync` adds new series entries as `pending` and preserves existing status/notes/target/exinu data
for surviving paths; removed series entries are dropped from the ledger. Review the diff carefully
before committing.

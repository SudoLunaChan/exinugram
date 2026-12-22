# Updating from upstream exteraGram

ExInuGram must stay a real fork of `exteraSquad/exteraGram`. Keep `main` mergeable with upstream
and preserve fork-only code at small, well-documented hook points.

## Remotes and baseline

```bash
git remote -v
# origin   https://github.com/SudoLunaChan/exinugram.git
# upstream https://github.com/exteraSquad/exteraGram.git
```

The fork's current upstream base is recorded in `.github/upstream-commit`. The **Upstream Watch**
workflow compares it with upstream `main` weekly and opens or updates an issue when it changes.

## Merge procedure

```bash
git fetch upstream
git switch main
git merge upstream/main
```

Prefer merge commits over rebasing shared history. Never force-push `main` without explicit
permission.

1. Resolve conflicts in favor of upstream for stock logic, then re-apply ExInuGram hooks.
2. Keep fork-only code under `TMessagesProj/src/main/java/com/exteragram/messenger/exinu/` and
   strings in `res/values/exinu.xml`.
3. Verify fork hooks still exist and compile:
   - `PasscodeActivity`: `exinu_account`, `handleSetupSubmit`, `PasscodeHelper.check`, `clearAll`
   - `PasscodeView`: lock verification and fingerprint guard
   - `LaunchActivity`: hidden-account startup fallback and `ExInuHooks.handleIntent`
   - `LoginActivity`: `ExInuHooks.onAuthSuccess`
   - `MessagesController.performLogout`: cleanup, hidden filtering, lock fallback
   - `AccountsUiHelper.activated()` plus `AlertsCreator`, `DialogsActivity`, `UserInfoActivity`
   - `GeneralPreferencesActivity`: appended `PASSCODE_SETTINGS`
4. Verify branding and attribution:
   - `values/extera.xml` and all `values-*/extera.xml` `Preferences` title use `ExInuGram`;
   - `HeaderSettingsCell` shows “Based on exteraGram” linking upstream;
   - `MainPreferencesActivity` source-code link points to the ExInuGram fork;
   - `TMessagesProj/build.gradle` names APKs `ExInuGram-...`.
5. Run:
   ```bash
   python3 scripts/port_ledger.py validate
   ```
   Note whether any upstream changes affect pending Inugram patches in `port/status.yaml`.
6. Push to `main` and wait for the **Build APK** workflow to pass.
7. After the merge builds, update the tracked baseline:
   ```bash
   git rev-parse upstream/main > .github/upstream-commit
   git add .github/upstream-commit
   git commit -m "Track upstream exteraGram baseline"
   git push origin main
   ```

## Upstream watch

`upstream-watch.yml` uses `gh api repos/exteraSquad/exteraGram/commits/main` with the workflow's
`GITHUB_TOKEN`. It updates an existing open issue titled “Upstream exteraGram update available”
instead of creating duplicates. If upstream history is rewritten or the baseline commit is
invalid, update `.github/upstream-commit` manually after a fresh merge.

## Inugram reference updates

Updating Inugram's reference snapshot is separate from merging exteraGram. See `docs/PORTING.md`
and run `python3 scripts/port_ledger.py sync` after replacing `third_party/inugram/`.

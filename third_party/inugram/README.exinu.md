# Inugram reference snapshot

This directory is a read-only reference copy of Inugram, used to port and audit
features for ExInuGram. It is **not** compiled into ExInuGram and is not a git
submodule.

- Upstream: <https://github.com/teidesu/inugram>
- Snapshot commit: see `REVISION`
- Upstream Telegram base at snapshot: see `upstream-commit`
- License: MIT, Copyright 2026 alina sireneva (see `LICENSE`)

What is included:

- `series`, `patches/`, `patches-native/` — the authoritative patch order and patch files
- `src/` — fork source and resources, **excluding** `src/native` (the Rust plugin engine)
- `sdk/`, `scripts/`, `changelogs/`, `FEATURES.md`, `UPSTREAM_AGENTS.md` — supporting upstream context

ExInuGram does not import Inugram's Rust plugin engine or its stgit-based
workflow. It uses exteraGram's plugin system and keeps stock exteraGram build
tooling. Patches here are reference material: port behavior into ExInuGram's
`com.exteragram.messenger.exinu.*` package and record the result in
`port/status.yaml`.

When syncing a newer Inugram snapshot, replace this directory's contents with a
fresh export and update `inugram.snapshot_commit` and `inugram.series_sha256`
through `scripts/port_ledger.py sync`.

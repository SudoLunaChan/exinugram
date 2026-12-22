# Inugram reference snapshot

This directory is a read-only reference copy of
[Inugram](https://github.com/teidesu/inugram) used to port selected features and fixes to
ExInuGram. It is **not** compiled into ExInuGram and its build scripts are not used by ExInuGram.

- Snapshot commit: `4a379d80cb78e65a090f17e041c540ffe8161b06` (see `REVISION`)
- Upstream license: MIT, `Copyright 2026 alina sireneva` (see `LICENSE`)
- Included: `series`, `patches/`, `patches-native/`, `src/` excluding `src/native/`, `sdk/`,
  `scripts/`, `changelogs/`, `FEATURES.md`, `UPSTREAM_AGENTS.md`
- Excluded on purpose: `.git/`, GitHub config, and `src/native/` (Inugram's Rust plugin engine,
  which ExInuGram does not use)

The Inugram patch series is mapped to ExInuGram work in
[`../../port/status.yaml`](../../port/status.yaml). After replacing this snapshot, run:

```bash
python3 scripts/port_ledger.py sync
python3 scripts/port_ledger.py validate
```

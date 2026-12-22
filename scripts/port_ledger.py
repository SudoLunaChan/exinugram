#!/usr/bin/env python3
"""Maintain the ExInuGram <-> Inugram port ledger (standard library only).

Usage:
    scripts/port_ledger.py sync
    scripts/port_ledger.py validate
    scripts/port_ledger.py report [--markdown]
    scripts/port_ledger.py triage [--status S] [--category C] [--priority P] [--limit N]
    scripts/port_ledger.py show PATCH_PATH

The ledger lives at port/status.yaml and deliberately uses a small, deterministic
YAML subset so it can be edited without third-party Python packages.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SERIES = ROOT / "third_party" / "inugram" / "series"
PATCHES = ROOT / "third_party" / "inugram" / "patches"
REVISION = ROOT / "third_party" / "inugram" / "REVISION"
LEDGER = ROOT / "port" / "status.yaml"
UPSTREAM_BASELINE = ROOT / ".github" / "upstream-commit"

VALID_STATUSES = [
    "ported",
    "partial",
    "adapted",
    "upstream",
    "skipped",
    "pending",
]
CATEGORIES = ["bugfix", "feature", "debloat", "hooks", "misc"]

# Curated triage hints used by `triage --priority security`.
PRIORITY_HINTS = {
    "security": (
        "passcode", "paranoia", "hidden", "panic", "biometric", "lock", "privacy",
        "telemetry", "safe-mode", "proxy", "leaks",
    ),
    "core": (
        "passcode", "paranoia", "multi-account", "switch-account", "settings-ui",
        "branding", "build-support", "defaults",
    ),
    "qol": (
        "message-menu", "reply", "forward", "download", "stickers", "navigation",
        "compact", "search", "folders", "stories", "profile",
    ),
}

IGNORE_PRIORITY = {"build", "branding"}


def read_series() -> list[str]:
    if not SERIES.exists():
        sys.exit(f"error: missing Inugram series: {SERIES}")
    entries = []
    for raw in SERIES.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        entries.append(line)
    return entries


def patch_title(patch_path: str) -> str:
    path = PATCHES / patch_path
    if not path.exists():
        return ""
    with path.open("r", encoding="utf-8", errors="replace") as handle:
        for i, line in enumerate(handle):
            if i > 200:
                break
            if line.startswith("Subject:"):
                return line[len("Subject:"):].strip()
    return ""


def python_list(values: list[str]) -> str:
    return json.dumps(values, ensure_ascii=False)


def ledger_meta(series: list[str]) -> dict[str, str]:
    inugram_commit = (
        REVISION.read_text(encoding="utf-8").strip() if REVISION.exists() else ""
    )
    extera_commit = (
        UPSTREAM_BASELINE.read_text(encoding="utf-8").strip()
        if UPSTREAM_BASELINE.exists()
        else ""
    )
    series_hash = hashlib.sha256(SERIES.read_bytes()).hexdigest() if SERIES.exists() else ""
    return {
        "schema": "1",
        "upstream_extera_commit": extera_commit,
        "inugram_repo": "https://github.com/teidesu/inugram",
        "inugram_commit": inugram_commit,
        "inugram_series_sha256": series_hash,
        "inugram_series_count": str(len(series)),
    }


def parse_ledger() -> tuple[dict[str, str], dict[str, dict]]:
    if not LEDGER.exists():
        return {}, {}
    meta: dict[str, str] = {}
    entries: dict[str, dict] = {}
    current: str | None = None
    current_list: str | None = None
    in_patches = False
    for raw in LEDGER.read_text(encoding="utf-8").splitlines():
        if not raw.strip() or raw.lstrip().startswith("#"):
            continue
        if not raw.startswith(" "):
            if raw.strip() == "patches:":
                in_patches = True
                current = None
                current_list = None
                continue
            if not in_patches:
                key, _, value = raw.partition(":")
                meta[key.strip()] = value.strip().strip('"')
            continue
        if not in_patches:
            continue
        if raw.startswith("  ") and not raw.startswith("    "):
            key, _, value = raw.strip().partition(":")
            current = key.strip()
            current_list = None
            entries[current] = {"status": value.strip().strip('"')}
            continue
        if current is None or not raw.startswith("    "):
            continue
        stripped = raw.strip()
        if stripped.startswith("- "):
            if current_list:
                entries[current].setdefault(current_list, []).append(
                    stripped[2:].strip().strip('"')
                )
            continue
        key, _, value = stripped.partition(":")
        key = key.strip()
        value = value.strip()
        current_list = key if value == "" else None
        if value == "":
            entries[current][key] = []
        elif value.startswith('"'):
            try:
                entries[current][key] = json.loads(value)
            except json.JSONDecodeError:
                entries[current][key] = value.strip('"')
        else:
            entries[current][key] = value
    return meta, entries


def dump_ledger(meta: dict[str, str], entries: dict[str, dict], order: list[str]) -> None:
    lines = [
        "# ExInuGram <-> Inugram port ledger.",
        "# Generated/maintained by scripts/port_ledger.py; edit status/target/exinu/notes in place.",
        "# Run `python3 scripts/port_ledger.py validate` after editing.",
        "",
        "schema: 1",
        f'upstream_extera_commit: "{meta.get("upstream_extera_commit", "")}"',
        f'inugram_repo: "{meta.get("inugram_repo", "https://github.com/teidesu/inugram")}"',
        f'inugram_commit: "{meta.get("inugram_commit", "")}"',
        f'inugram_series_sha256: "{meta.get("inugram_series_sha256", "")}"',
        f'inugram_series_count: {meta.get("inugram_series_count", "0")}',
        "",
        "status_values:",
        "  - ported",
        "  - partial",
        "  - adapted",
        "  - upstream",
        "  - skipped",
        "  - pending",
        "",
        "patches:",
    ]
    for patch in order:
        entry = entries.get(patch, {"status": "pending"})
        status = entry.get("status", "pending")
        lines.append(f"  {patch}:")
        lines.append(f"    status: {status}")
        title = entry.get("title") or patch_title(patch)
        if title:
            lines.append(f"    title: {json.dumps(title, ensure_ascii=False)}")
        category = entry.get("category") or patch.split("/", 1)[0]
        lines.append(f"    category: {category}")
        if entry.get("priority"):
            lines.append(f"    priority: {entry['priority']}")
        for key in ("target", "exinu"):
            values = entry.get(key) or []
            if values:
                lines.append(f"    {key}:")
                for value in values:
                    lines.append(f"      - {json.dumps(value, ensure_ascii=False)}")
        notes = entry.get("notes") or ""
        if notes:
            lines.append(f"    notes: {json.dumps(notes, ensure_ascii=False)}")
    LEDGER.parent.mkdir(parents=True, exist_ok=True)
    LEDGER.write_text("\n".join(lines) + "\n", encoding="utf-8")


def visible_order(series: list[str]) -> list[str]:
    # The series file is newest-first in Inugram; keep its order for deterministic diffs.
    return series


def is_security(patch: str) -> bool:
    lower = patch.lower()
    if not lower.startswith(("feature/", "bugfix/", "hooks/", "misc/", "debloat/")):
        return False
    parts = lower.split("/", 1)[1]
    if any(token in parts for token in IGNORE_PRIORITY):
        return False
    return any(token in parts for token in PRIORITY_HINTS["security"])


def priority_for(patch: str) -> str:
    if is_security(patch):
        return "security"
    lower = patch.lower().split("/", 1)[-1]
    if any(token in lower for token in PRIORITY_HINTS["core"]):
        return "core"
    if any(token in lower for token in PRIORITY_HINTS["qol"]):
        return "qol"
    return "normal"


def cmd_sync(args: argparse.Namespace) -> int:
    series = read_series()
    old_meta, entries = parse_ledger()
    # Preserve existing manual data, fill in new defaults.
    for patch in series:
        entry = entries.setdefault(patch, {"status": "pending"})
        entry.pop("title", None)
        entry.setdefault("status", "pending")
        entry.setdefault("category", patch.split("/", 1)[0])
    # Remove entries that are no longer in series, but never silently during validation.
    removed = [p for p in entries if p not in set(series)]
    for patch in removed:
        del entries[patch]
    meta = ledger_meta(series)
    meta["inugram_repo"] = old_meta.get("inugram_repo", meta["inugram_repo"])
    # Upstream baseline is maintained explicitly in .github/upstream-commit.
    dump_ledger(meta, entries, visible_order(series))
    print(f"Synced {len(series)} patches into {LEDGER.relative_to(ROOT)}"
          + (f" (removed {len(removed)} stale entries)" if removed else ""))
    return 0


def cmd_validate(args: argparse.Namespace) -> int:
    series = read_series()
    if not LEDGER.exists():
        print("error: port/status.yaml is missing; run scripts/port_ledger.py sync", file=sys.stderr)
        return 1
    meta, entries = parse_ledger()
    errors: list[str] = []
    expected_meta = ledger_meta(series)
    for key in ("inugram_commit", "inugram_series_sha256"):
        if meta.get(key) != expected_meta[key]:
            errors.append(
                f"metadata {key} is {meta.get(key)!r}, expected {expected_meta[key]!r}; "
                "run scripts/port_ledger.py sync"
            )
    if len(series) != len(set(series)):
        errors.append("third_party/inugram/series contains duplicate entries")
    missing = [p for p in series if p not in entries]
    extra = [p for p in entries if p not in set(series)]
    if missing:
        errors.append(f"missing {len(missing)} series entries (first: {missing[0]})")
    if extra:
        errors.append(f"{len(extra)} ledger entries not in series (first: {extra[0]})")
    for patch, entry in entries.items():
        status = entry.get("status", "")
        if status not in VALID_STATUSES:
            errors.append(f"{patch}: invalid status {status!r}")
        if not entry.get("title"):
            print(f"warning: {patch}: no title", file=sys.stderr)
        if not (PATCHES / patch).exists():
            errors.append(f"{patch}: patch file is missing from snapshot")
        if status in ("ported", "partial", "adapted"):
            if not entry.get("target") and not entry.get("exinu") and not entry.get("notes"):
                errors.append(
                    f"{patch}: status {status} needs target/exinu paths or notes"
                )
            for target in entry.get("target", []) + entry.get("exinu", []):
                if not (ROOT / target).exists():
                    errors.append(f"{patch}: listed path does not exist: {target}")
    if errors:
        for error in errors:
            print(f"error: {error}", file=sys.stderr)
        return 1
    print(f"OK: {len(series)} patches, ledger valid, series sha256={expected_meta['inugram_series_sha256'][:12]}...")
    return 0


def cmd_report(args: argparse.Namespace) -> int:
    series = read_series()
    _, entries = parse_ledger()
    counts: Counter[tuple[str, str]] = Counter()
    for patch in series:
        entry = entries.get(patch, {})
        status = entry.get("status", "pending")
        category = entry.get("category", patch.split("/", 1)[0])
        counts[(category, status)] += 1
    total_by_status = Counter()
    for (_, status), count in counts.items():
        total_by_status[status] += count
    if args.markdown:
        print("| Category | " + " | ".join(VALID_STATUSES) + " | Total |")
        print("| --- | " + " | ".join("---:" for _ in VALID_STATUSES) + " | ---: |")
        for category in CATEGORIES:
            row = [counts[(category, s)] for s in VALID_STATUSES]
            print(f"| {category} | " + " | ".join(str(n) for n in row) + f" | {sum(row)} |")
        row = [total_by_status[s] for s in VALID_STATUSES]
        print("| **Total** | " + " | ".join(f"**{n}**" for n in row) + f" | **{sum(row)}** |")
    else:
        print(f"Total patches: {len(series)}")
        for status in VALID_STATUSES:
            print(f"  {status:9s} {total_by_status.get(status, 0):3d}")
        print()
        print("By category:")
        for category in CATEGORIES:
            row = "  ".join(
                f"{s}={counts[(category, s)]}" for s in VALID_STATUSES if counts[(category, s)]
            )
            print(f"  {category:8s} {row or 'pending=' + str(sum(1 for p in series if p.startswith(category + '/')))}")
    return 0


def cmd_triage(args: argparse.Namespace) -> int:
    series = read_series()
    _, entries = parse_ledger()
    selected = []
    for patch in series:
        entry = entries.get(patch, {})
        status = entry.get("status", "pending")
        category = patch.split("/", 1)[0]
        priority = priority_for(patch)
        if args.status and status != args.status:
            continue
        if args.category and category != args.category:
            continue
        if args.priority and priority != args.priority:
            continue
        selected.append((priority, patch, status, entry.get("title") or patch_title(patch)))
    limit = args.limit or 40
    print(f"Showing {min(limit, len(selected))} of {len(selected)} matching patches")
    for priority, patch, status, title in selected[:limit]:
        print(f"[{status:7s}] [{priority:8s}] {patch}\n    {title}")
    if len(selected) > limit:
        print(f"... {len(selected) - limit} more (raise --limit to see them)")
    return 0


def cmd_show(args: argparse.Namespace) -> int:
    series = read_series()
    _, entries = parse_ledger()
    patch = args.patch
    if patch not in set(series):
        print(f"error: {patch!r} is not in third_party/inugram/series", file=sys.stderr)
        return 1
    print(f"patch: {patch}")
    print(f"title: {entries.get(patch, {}).get('title') or patch_title(patch)}")
    entry = entries.get(patch, {})
    for key in ("status", "category", "priority", "notes"):
        if entry.get(key):
            print(f"{key}: {entry[key]}")
    for key in ("target", "exinu"):
        if entry.get(key):
            print(f"{key}:")
            for value in entry[key]:
                print(f"  - {value}")
    patch_file = PATCHES / patch
    if patch_file.exists():
        text = patch_file.read_text(encoding="utf-8", errors="replace")
        files = re.findall(r"^diff --git a/(\S+) b/", text, flags=re.M)
        print(f"files ({len(files)}):")
        for path in files:
            print(f"  - {path}")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)
    sub.add_parser("sync", help="add new series patches and refresh metadata")
    sub.add_parser("validate", help="validate ledger against the Inugram snapshot")
    report = sub.add_parser("report", help="summarize port status")
    report.add_argument("--markdown", action="store_true")
    triage = sub.add_parser("triage", help="list patches by status/category/priority")
    triage.add_argument("--status", choices=VALID_STATUSES)
    triage.add_argument("--category", choices=CATEGORIES)
    triage.add_argument("--priority", choices=["security", "core", "qol", "normal"])
    triage.add_argument("--limit", type=int, default=40)
    show = sub.add_parser("show", help="show one ledger entry and its patch files")
    show.add_argument("patch")
    args = parser.parse_args()
    if args.command == "sync":
        return cmd_sync(args)
    if args.command == "validate":
        return cmd_validate(args)
    if args.command == "report":
        return cmd_report(args)
    if args.command == "triage":
        return cmd_triage(args)
    if args.command == "show":
        return cmd_show(args)
    return 2


if __name__ == "__main__":
    raise SystemExit(main())

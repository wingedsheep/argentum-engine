#!/usr/bin/env python3
"""
Verify that unchecked entries in active set and deck checklists are genuinely
unimplemented, by cross-referencing card names against the corresponding
`mtg-sets/.../<set>/cards/` Kotlin sources.

Set checklists require a printing in that set. A preconstructed deck can also
draw on other sets, including the associated expansion and its basic lands.

A card counts as implemented if its display name matches:
  - a `card` or `basicLand` DSL declaration (`CardDefinition`)
  - a `name = "Name",` field on a `Printing(...)` row (reprints)

DFC / Adventure entries in the backlog use `Front // Back` — only the front
face is matched against Kotlin names, since that is what the engine registers.

Usage:
  scripts/check-backlog-implementations.py             # report drift, exit 1 if any
  scripts/check-backlog-implementations.py --check     # same as default
  scripts/check-backlog-implementations.py --fix       # tick `[x]` for implemented cards
"""

from __future__ import annotations

import argparse
import re
import sys
from dataclasses import dataclass, field
from functools import lru_cache
from pathlib import Path

from card_coverage import CARD_DSL_RE, PRINTING_NAME_RE, unescape_kotlin
from set_dirs import dir_for_codes, set_dir_paths

REPO_ROOT = Path(__file__).resolve().parent.parent
BACKLOG_GLOB = "backlog/sets/*/cards.md"
DECKS_GLOB = "backlog/sets/*/decks/*.md"

SET_CODE_RE = re.compile(r"^#\s+.*\(([A-Z0-9]+)\)\s+-\s+Card Checklist", re.MULTILINE)
# Tokens and intermediate effect results can also have a name field.
PRINTING_RE = re.compile(r"\bPrinting\([^()]*?" + PRINTING_NAME_RE.pattern)
UNCHECKED_LINE_RE = re.compile(r"^- \[ \] (.+)$")
UNCHECKED_DECK_LINE_RE = re.compile(r"^- \[ \] (?:\d+\s+)?(.+)$")


@dataclass
class SetReport:
    backlog_path: Path
    set_code: str | None
    cards_dir: Path | None
    unchecked: list[tuple[int, str]] = field(default_factory=list)  # (line_no, raw_name)
    implemented_names: set[str] = field(default_factory=set)
    drifters: list[tuple[int, str]] = field(default_factory=list)  # (line_no, raw_name)


def front_face(name: str) -> str:
    """Strip ` // back` suffix from DFC/adventure names."""
    return name.split(" // ", 1)[0].strip()


def scan_backlog(path: Path) -> tuple[str | None, list[tuple[int, str]]]:
    text = path.read_text(encoding="utf-8")
    set_code_match = SET_CODE_RE.search(text)
    set_code = set_code_match.group(1) if set_code_match else None
    unchecked: list[tuple[int, str]] = []
    for line_no, line in enumerate(text.splitlines(), start=1):
        m = UNCHECKED_LINE_RE.match(line)
        if m:
            unchecked.append((line_no, m.group(1).strip()))
    return set_code, unchecked


def scan_deck(path: Path) -> tuple[str | None, list[tuple[int, str]]]:
    """Deck files (backlog/sets/<set>/decks/<deck>.md) use `- [ ] N CardName`
    and have no embedded set-code header — derive the set code from the
    sibling `../cards.md` instead.
    """
    set_code: str | None = None
    sibling_cards = path.parent.parent / "cards.md"
    if sibling_cards.is_file():
        m = SET_CODE_RE.search(sibling_cards.read_text(encoding="utf-8"))
        if m:
            set_code = m.group(1)
    unchecked: list[tuple[int, str]] = []
    for line_no, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        m = UNCHECKED_DECK_LINE_RE.match(line)
        if m:
            unchecked.append((line_no, m.group(1).strip()))
    return set_code, unchecked


@lru_cache(maxsize=None)
def scan_implementations(cards_dir: Path) -> set[str]:
    names: set[str] = set()
    for kt in cards_dir.glob("*.kt"):
        text = kt.read_text(encoding="utf-8")
        for pattern in (CARD_DSL_RE, PRINTING_RE):
            names.update(front_face(unescape_kotlin(n)) for n in pattern.findall(text))
    return names


@lru_cache(maxsize=1)
def card_directories() -> dict[str, Path]:
    paths = set_dir_paths()
    return {code.upper(): paths[name] / "cards" for code, name in dir_for_codes().items()}


@lru_cache(maxsize=1)
def deck_card_names() -> set[str]:
    return set().union(*(scan_implementations(path) for path in card_directories().values()))


def build_report(backlog_path: Path, *, kind: str = "checklist") -> SetReport:
    if kind == "deck":
        set_code, unchecked = scan_deck(backlog_path)
    else:
        set_code, unchecked = scan_backlog(backlog_path)
    cards_dir = card_directories().get(set_code) if set_code else None
    implemented = scan_implementations(cards_dir) if cards_dir else set()
    if kind == "deck" and set_code and unchecked:
        implemented = deck_card_names()
    drifters = [
        (line_no, raw)
        for line_no, raw in unchecked
        if front_face(raw) in implemented
    ]
    return SetReport(
        backlog_path=backlog_path,
        set_code=set_code,
        cards_dir=cards_dir,
        unchecked=unchecked,
        implemented_names=implemented,
        drifters=drifters,
    )


def fix(report: SetReport) -> int:
    """Tick `[x]` for each drifting line. Returns count of edits made."""
    if not report.drifters:
        return 0
    lines = report.backlog_path.read_text(encoding="utf-8").splitlines(keepends=True)
    drifter_line_nos = {line_no for line_no, _ in report.drifters}
    edited = 0
    for idx in range(len(lines)):
        line_no = idx + 1
        if line_no in drifter_line_nos and lines[idx].startswith("- [ ] "):
            lines[idx] = "- [x] " + lines[idx][len("- [ ] "):]
            edited += 1
    report.backlog_path.write_text("".join(lines), encoding="utf-8")
    return edited


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--check", action="store_true", help="report drift, exit 1 if any (default)")
    group.add_argument("--fix", action="store_true", help="tick `[x]` for implemented entries in place")
    args = parser.parse_args()

    files = sorted(REPO_ROOT.glob(BACKLOG_GLOB))
    deck_files = sorted(REPO_ROOT.glob(DECKS_GLOB))
    if not files and not deck_files:
        print(f"No files matched {BACKLOG_GLOB} or {DECKS_GLOB}", file=sys.stderr)
        return 1

    reports = [build_report(p) for p in files] + [
        build_report(p, kind="deck") for p in deck_files
    ]

    missing_set_code = [r for r in reports if r.set_code is None]
    drifting = [r for r in reports if r.drifters]

    if args.fix:
        total = 0
        for r in drifting:
            n = fix(r)
            total += n
            print(f"fixed {n} entr{'y' if n == 1 else 'ies'}: {r.backlog_path.relative_to(REPO_ROOT)}")
        for r in missing_set_code:
            print(
                f"skipped (no set code in header): {r.backlog_path.relative_to(REPO_ROOT)}",
                file=sys.stderr,
            )
        if total == 0:
            print("no implemented-but-unchecked entries found")
        else:
            print(f"\nticked {total} entr{'y' if total == 1 else 'ies'} across {len(drifting)} file(s)")
            print("run `just fix-backlog` to resync the `**Implemented:** N / M` headers")
        return 0

    # --check (default)
    if drifting:
        for r in drifting:
            rel = r.backlog_path.relative_to(REPO_ROOT)
            print(f"{rel} ({r.set_code}): {len(r.drifters)} implemented but unchecked")
            for line_no, raw in r.drifters:
                print(f"  L{line_no}: {raw}")
        total = sum(len(r.drifters) for r in drifting)
        print(
            f"\n{total} entr{'y' if total == 1 else 'ies'} across {len(drifting)} file(s) "
            f"should be `[x]`. Run `just fix-backlog-implementations` to tick them.",
            file=sys.stderr,
        )
        return 1
    for r in missing_set_code:
        print(f"warning: no set code in header: {r.backlog_path.relative_to(REPO_ROOT)}")
    print(f"all {len(reports)} backlog file(s) checked; no implemented-but-unchecked entries")
    return 0


if __name__ == "__main__":
    sys.exit(main())

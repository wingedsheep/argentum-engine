"""Shared card eligibility and Kotlin name scanning for coverage and backlog generation."""

from __future__ import annotations

import re
from urllib.parse import quote

# Scryfall layouts that are not cards. Most sets file their tokens under a separate `t<code>` set,
# but a few number them inside the main set — duel decks (DDQ #77–80) and Global Series (GS1's
# double-faced Mowu) — and those rows came back from `set:<code>` and sat in the denominator
# forever. The engine has no `CardDefinition` and no `Printing` row for a token by design: token art
# lives in its set object's `tokenArt` as `TokenPrinting`s. So a set that has authored every card it
# prints must be able to read 100%, and these can never be "implemented" in the sense the count
# means. Dropped at the fetch site so every consumer of the cache — `card-status`, `gen-set-totals`
# (the Set Completion resource) and `assay-ready.py`, which reuses `build_report` — inherits it.
NON_CARD_LAYOUTS = {"token", "double_faced_token", "emblem"}

# The `(?:[^"\\]|\\.)*` body (rather than `[^"]+`) is load-bearing: a handful of real card
# names embed escaped double quotes — `card("Kongming, \\"Sleeping Dragon\\"")` — and a naive
# `[^"]+` truncates at the first `\\"`, so the card reads as missing from a set that has it.
# Captured values are Kotlin string literals; unescape them before comparing to Scryfall names.
CARD_DSL_RE = re.compile(r'\b(?:card|basicLand)\(\s*"((?:[^"\\]|\\.)*)"')
PRINTING_NAME_RE = re.compile(r'\bname\s*=\s*"((?:[^"\\]|\\.)*)"')


def unescape_kotlin(literal: str) -> str:
    """Turn the body of a Kotlin string literal back into the value it denotes."""
    return re.sub(r'\\(.)', r'\1', literal)


def exclusive_oracle_ids(code: str, base: str, get) -> set[str] | None:
    """Scryfall counts sets across printings of an Oracle identity, including aliases.
    A debut printing (-is:reprint) on its own doesn't establish continued exclusivity.
    """
    if code.upper() != "SLD":
        return None
    url = f"{base}/cards/search?q={quote('set:sld sets=1')}&unique=cards"
    ids = set()
    while url:
        page = get(url)
        ids.update(card["oracle_id"] for card in page["data"] if card.get("oracle_id"))
        url = page["next_page"] if page.get("has_more") else None
    return ids


def eligible_for_coverage(code: str, card: dict, exclusive_ids: set[str] | None = None) -> bool:
    if card.get("layout") in NON_CARD_LAYOUTS:
        return False
    if code.upper() == "SLD":
        if not exclusive_ids or card.get("oracle_id") not in exclusive_ids:
            return False
    elif code.upper() != "UNF":
        return True
    # Unfinity's real-world tasks (e.g. Dart Throw) are acorn cards. The other
    # mechanics, including sticker sheets and Attraction decks, can be modeled
    # as game state. Commander legality alone counts even after bans elsewhere.
    return card.get("security_stamp") != "acorn" and any(
        fmt != "future" and status in ("legal", "restricted")
        for fmt, status in card["legalities"].items()
    )

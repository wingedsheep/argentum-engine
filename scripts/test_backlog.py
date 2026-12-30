"""Regression tests for the offline backlog checks."""

from pathlib import Path
import runpy
import sys
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch

SCRIPTS = Path(__file__).resolve().parent
sys.path.insert(0, str(SCRIPTS))
counts = runpy.run_path(str(SCRIPTS / "check-card-counts.py"))
implementations = runpy.run_path(str(SCRIPTS / "check-backlog-implementations.py"))


class BacklogTest(unittest.TestCase):
    def setUp(self):
        directory = TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root = Path(directory.name)
        self.cards = self.root / "cards.md"

    def test_section_drift_even_when_header_matches(self):
        self.cards.write_text(
            "**Implemented:** 1 / 2\n\n"
            "| Section | Total | Done |\n"
            "| White   | 3     | 0    |\n"
            "## White (2)\n- [x] One\n- [ ] Two\n"
        )
        report = counts["scan"](self.cards)
        self.assertTrue(report.drifts)
        counts["fix"](report)
        self.assertIn("\n\n| Section | Total | Done |\n| White   | 2     | 1    |", self.cards.read_text())
        self.assertFalse(counts["scan"](self.cards).drifts)

    def test_duplicates_are_reported_without_deleting_a_row(self):
        self.cards.write_text("**Implemented:** 0 / 1\n\n- [x] One\n- [ ] One\n")
        report = counts["scan"](self.cards)
        self.assertEqual(report.duplicates, ["One"])
        counts["fix"](report)
        self.assertEqual(self.cards.read_text().count("One"), 2)

    def test_decks_can_borrow_cards_but_sets_require_their_own_printing(self):
        local = self.root / "local"
        other = self.root / "other"
        local.mkdir()
        other.mkdir()
        (local / "reprint.kt").write_text('val x = Printing(oracleId = "id", name = "Duo // Back")')
        (other / "cards.kt").write_text(
            'basicLand("Island") {}\n'
            'card("The \\"Hero\\"") { token(name = "Wolf") }\n'
        )
        self.cards.write_text(
            "# Sample (P2A) - Card Checklist\n- [ ] Duo // Back\n- [ ] Island\n"
        )
        deck = self.root / "decks" / "sample.md"
        deck.parent.mkdir()
        deck.write_text('- [ ] 8 Island\n- [ ] 1 The "Hero"\n- [ ] 1 Wolf\n- [ ] 1 Missing\n')
        build = implementations["build_report"]
        fix = implementations["fix"]
        self.addCleanup(implementations["deck_card_names"].cache_clear)
        self.addCleanup(implementations["scan_implementations"].cache_clear)
        with patch.dict(build.__globals__, card_directories=lambda: {"P2A": local, "P2B": other}):
            self.assertEqual(fix(build(self.cards)), 1)
            self.assertIn("- [ ] Island", self.cards.read_text())
            self.assertEqual(fix(build(deck, kind="deck")), 2)
            self.assertEqual(fix(build(deck, kind="deck")), 0)
            self.assertEqual(deck.read_text(),
                             '- [x] 8 Island\n- [x] 1 The "Hero"\n- [ ] 1 Wolf\n- [ ] 1 Missing\n')


if __name__ == "__main__":
    unittest.main()

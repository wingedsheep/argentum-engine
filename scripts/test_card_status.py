"""Set-specific eligibility and cache handling for Set Completion."""

import json
from pathlib import Path
import runpy
import sys
from tempfile import TemporaryDirectory
import unittest

SCRIPTS = Path(__file__).resolve().parent
sys.path.insert(0, str(SCRIPTS))
status = runpy.run_path(str(SCRIPTS / "card-status"))


class CardStatusTest(unittest.TestCase):
    def test_unfinity_requires_a_current_format_and_no_acorn(self):
        eligible = status["eligible_for_coverage"]
        commander_only = {"legalities": {"legacy": "banned", "commander": "legal"}}
        self.assertTrue(eligible("unf", commander_only))
        self.assertTrue(eligible("UNF", {"legalities": {"vintage": "restricted"}}))
        self.assertFalse(eligible("UNF", dict(commander_only, security_stamp="acorn")))
        self.assertFalse(eligible("UNF", dict(commander_only, layout="token")))
        unplayable = {"legalities": {"future": "legal", "legacy": "banned", "commander": "not_legal"}}
        self.assertFalse(eligible("UNF", unplayable))
        self.assertTrue(eligible("LEA", unplayable))

    def test_only_unfinity_needs_to_refresh_its_old_cache(self):
        fresh = status["is_cache_fresh"]
        old = {"_v": 9, "released_at": "2022-10-07"}
        self.assertFalse(fresh("UNF", old))
        self.assertTrue(fresh("DMU", old))

        # The offline generator must keep the published UNF total until a refresh.
        with TemporaryDirectory() as directory:
            path = Path(directory) / "set-unf.json"
            path.write_text(json.dumps(old), encoding="utf-8")
            self.assertIsNone(status["read_coverage_cache"]("unf", path))
            self.assertEqual(status["read_coverage_cache"]("DMU", path), old)


if __name__ == "__main__":
    unittest.main()

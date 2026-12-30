"""Set-specific eligibility and cache handling for Set Completion."""

import json
from pathlib import Path
import runpy
import sys
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch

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

    def test_secret_lair_tracks_legal_oracle_exclusives_without_losing_print_metadata(self):
        def card(name, oracle_id, **legalities):
            return {"name": name, "oracle_id": oracle_id, "legalities": legalities}

        rows = [
            card("Exclusive", "one", commander="legal"),
            card("Restricted", "two", vintage="restricted"),
            card("Future", "three", future="legal", modern="banned"),
            card("Alias reprinted elsewhere", "four", legacy="legal"),
            dict(card("Token", "five", vintage="legal"), layout="token"),
        ]
        def get(url):
            if "/sets/" in url:
                return {"released_at": "2019-12-02", "set_type": "box"}
            if "sets%3D1" in url:
                return {"data": rows[:1], "has_more": True, "next_page": "next"}
            if url == "next":
                return {"data": [rows[1], rows[2], rows[4]]}
            return {"data": rows + [dict(rows[0], collector_number="2")]}

        fetch = status["fetch_from_scryfall"]
        with patch.dict(fetch.__globals__, scryfall_get=get):
            payload = fetch("sld")
        self.assertEqual(payload["draft_names"], ["Exclusive", "Restricted"])
        self.assertEqual(payload["extra_names"], [])
        self.assertEqual(payload["extra_products"], {})
        self.assertIn("Alias reprinted elsewhere", payload["cards"])
        self.assertTrue(status["is_cache_fresh"]("SLD", payload))
        self.assertFalse(status["is_cache_fresh"]("SLD", dict(payload, checked_at="2019-12-02")))

    def test_filtered_sets_need_to_refresh_their_old_cache(self):
        fresh = status["is_cache_fresh"]
        old = {"_v": 9, "released_at": "2022-10-07"}
        self.assertFalse(fresh("UNF", old))
        self.assertFalse(fresh("SLD", old))
        self.assertTrue(fresh("DMU", old))

        # The offline generator must keep the published UNF total until a refresh.
        with TemporaryDirectory() as directory:
            path = Path(directory) / "set-unf.json"
            path.write_text(json.dumps(old), encoding="utf-8")
            self.assertIsNone(status["read_coverage_cache"]("unf", path))
            self.assertIsNone(status["read_coverage_cache"]("SLD", path))
            self.assertEqual(status["read_coverage_cache"]("DMU", path), old)


if __name__ == "__main__":
    unittest.main()

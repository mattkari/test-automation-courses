"""These tests read the real feature files. They keep the tags and the area map in step."""
import unittest

import helpers  # noqa: F401
from read_pack import PRACTICE, read_pack
from select_run import read_areas


class RealPackTest(unittest.TestCase):
    def setUp(self):
        self.pack = read_pack()
        self.known_tags = {row["tag"] for row in read_areas(PRACTICE / "areas.csv").values()}

    def test_every_scenario_has_an_area_that_is_on_the_map(self):
        for scenario in self.pack:
            area_tags = {tag for tag in scenario["tags"] if tag.startswith("@area")}
            with self.subTest(scenario["name"]):
                self.assertTrue(area_tags, "no area tag: no ticket would ever select this scenario")
                self.assertLessEqual(area_tags, self.known_tags, "area tag is not in areas.csv")

    def test_the_core_is_not_empty_and_not_everything(self):
        core = [scenario for scenario in self.pack if "@core" in scenario["tags"]]
        self.assertGreater(len(core), 0)
        self.assertLess(len(core), len(self.pack) / 2, "a core of half the pack selects nothing")


if __name__ == "__main__":
    unittest.main()

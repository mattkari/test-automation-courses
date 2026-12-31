"""The selector. Run all tests with:  python3 -m unittest discover -s scripts/tests"""
import json
import tempfile
import unittest
from pathlib import Path

import helpers  # noqa: F401  (makes the scripts importable)
from select_run import belongs_to, choose, quoted, read_areas, read_ticket, report

AREAS = {
    "Cart": {"tag": "@area-cart"},
    "Checkout": {"tag": "@area-checkout"},
    "Search": {"tag": "@area-search"},
    "Rentals": {"tag": "@area-rentals"},
}


def scenario(*tags):
    return {"name": "any", "tags": set(tags)}


PACK = [
    scenario("@area-cart", "@core"),
    scenario("@area-cart"),
    scenario("@area-checkout", "@core"),
    scenario("@area-search"),
    scenario("@area-search"),
    scenario("@area-search"),
]


class ChooseTest(unittest.TestCase):
    def test_one_area_adds_the_core(self):
        run = choose(["Search"], AREAS, PACK)
        self.assertEqual("selected", run["mode"])
        self.assertEqual("(@area-search or @core) and not @quarantine", run["filter"])
        self.assertEqual(5, run["expected"])  # 3 search + 2 core

    def test_a_core_scenario_in_a_chosen_area_counts_once(self):
        run = choose(["Cart"], AREAS, PACK)
        self.assertEqual(3, run["expected"])  # 2 cart + 2 core - 1 that is both

    def test_two_areas(self):
        run = choose(["Cart", "Search"], AREAS, PACK)
        self.assertEqual("(@area-cart or @area-search or @core) and not @quarantine", run["filter"])
        self.assertEqual(6, run["expected"])

    def test_the_same_area_twice_is_one_area(self):
        self.assertEqual(choose(["Cart"], AREAS, PACK), choose(["Cart", "Cart"], AREAS, PACK))

    def test_no_area_runs_the_whole_pack(self):
        run = choose([], AREAS, PACK)
        self.assertEqual("whole", run["mode"])
        self.assertEqual(6, run["expected"])
        self.assertEqual(["the ticket names no area"], run["reasons"])

    def test_an_unknown_area_runs_the_whole_pack_and_says_why(self):
        run = choose(["Warehouse"], AREAS, PACK)
        self.assertEqual("whole", run["mode"])
        self.assertEqual(['unknown area "Warehouse"'], run["reasons"])

    def test_one_unknown_area_next_to_a_known_one_is_enough(self):
        self.assertEqual("whole", choose(["Cart", "Warehouse"], AREAS, PACK)["mode"])

    def test_a_misspelt_area_gets_a_hint_but_no_guess(self):
        run = choose(["Chekout"], AREAS, PACK)
        self.assertEqual("whole", run["mode"])
        self.assertIn("Did you mean Checkout?", run["reasons"][0])

    def test_an_area_without_scenarios_runs_the_whole_pack_and_warns(self):
        run = choose(["Rentals"], AREAS, PACK)
        self.assertEqual("whole", run["mode"])
        self.assertIn("Rentals has no scenarios. NOBODY TESTS IT", run["reasons"][0])

    def test_quarantine_is_not_expected_but_reported(self):
        pack = PACK + [scenario("@area-search", "@quarantine")]
        run = choose(["Search"], AREAS, pack)
        self.assertEqual(5, run["expected"])
        self.assertIn("  NOT COVERED: 1 scenarios in quarantine", report(run, pack))


class TicketTest(unittest.TestCase):
    def write(self, text):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        path = Path(folder.name) / "ticket.json"
        path.write_text(text, encoding="utf-8")
        return path

    def test_a_good_ticket(self):
        ticket, problem = read_ticket(self.write('{"key": "SHOP-1", "areas": ["Cart"]}'))
        self.assertIsNone(problem)
        self.assertEqual(["Cart"], ticket["areas"])

    def test_problems_are_named(self):
        self.assertEqual("there is no ticket file", read_ticket("no-such-file.json")[1])
        self.assertEqual("the ticket file is not valid JSON", read_ticket(self.write("areas: Cart"))[1])
        self.assertEqual("the ticket has no list of areas", read_ticket(self.write('{"areas": "Cart"}'))[1])

    def test_the_ticket_must_belong_to_the_branch(self):
        self.assertTrue(belongs_to("SHOP-214", "feature/SHOP-214-cart-table"))
        self.assertFalse(belongs_to("SHOP-21", "feature/SHOP-214-cart-table"))
        self.assertFalse(belongs_to("", "feature/SHOP-214-cart-table"))

    def test_text_from_a_ticket_stays_on_one_line(self):
        printed = quoted("Cart\n::error::I am a command")
        self.assertNotIn("\n", printed)
        self.assertEqual("Cart\n::error::I am a command", json.loads(printed))


class AreaMapTest(unittest.TestCase):
    def test_a_tag_with_an_expression_inside_is_refused(self):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "areas.csv"
            path.write_text("area,tag,owner\nCart,@area-cart or @x,A\n", encoding="utf-8")
            with self.assertRaises(ValueError):
                read_areas(path)


if __name__ == "__main__":
    unittest.main()

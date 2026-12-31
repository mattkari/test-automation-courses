import datetime
import unittest

import helpers  # noqa: F401
from check_cuts import find_problems
from propose_cuts import add_facts, propose

TODAY = datetime.date(2027, 1, 20)


def facts(*rows):
    """Each row: id, requirement, history, seconds, proves a result, journey."""
    scenarios = [{"id": r[0], "scenario": r[0], "xray_requirement": r[1], "history": r[2],
                  "retry_passes": "0", "run_time_s": str(r[3]), "journey": r[5]} for r in rows]
    checks = [{"id": r[0], "proves_result": r[4]} for r in rows]
    journeys = [{"journey": "Minor", "likelihood": "1", "impact": "2"},
                {"journey": "Major", "likelihood": "5", "impact": "5"}]
    triage = [{"id": "explained"}]
    return add_facts(scenarios, checks, journeys, triage)


class ProposeTest(unittest.TestCase):
    def flags(self, *rows):
        return {row["id"]: row["flags"] for row in propose(facts(*rows))}

    def test_a_test_that_never_failed_is_not_flagged_for_that(self):
        self.assertEqual({}, self.flags(("quiet", "R-1", "PPPP", 20, "yes", "Minor")))

    def test_the_weaker_duplicate_is_flagged(self):
        self.assertEqual({"weak": "DUPLICATE + WEAK CHECK"}, self.flags(
            ("strong", "R-1", "PPPP", 90, "yes", "Major"), ("weak", "R-1", "PPPP", 5, "no", "Major")))

    def test_tests_without_a_requirement_are_not_duplicates(self):
        self.assertEqual({}, self.flags(("a", "", "PP", 5, "yes", "Minor"), ("b", "", "PP", 5, "yes", "Minor")))

    def test_only_unexplained_failures_count(self):
        self.assertEqual({"unknown": "UNEXPLAINED"}, self.flags(
            ("explained", "R-1", "PFPP", 5, "yes", "Major"), ("unknown", "R-2", "PFPP", 5, "yes", "Major")))

    def test_slow_needs_a_low_risk_too(self):
        self.assertEqual({"minor": "SLOW"}, self.flags(
            ("minor", "R-1", "PP", 200, "yes", "Minor"), ("major", "R-2", "PP", 200, "yes", "Major"),
            ("unmapped", "R-3", "PP", 200, "yes", "")))

    def test_the_last_test_of_a_requirement_gets_a_warning(self):
        row = propose(facts(("last", "R-1", "PP", 5, "no", "Major")))[0]
        self.assertIn("no unflagged test is left for R-1", row["warning"])
        self.assertEqual("", row["decision"])


class ApprovedCutsTest(unittest.TestCase):
    def problems(self, reason="T03 proves more", by="A. Person", on="2027-01-20", cut_id="T04"):
        cut = {"id": cut_id, "reason": reason, "approved_by": by, "approved_on": on}
        return find_problems([cut], {"T04"}, TODAY)

    def test_a_complete_record(self):
        self.assertEqual([], self.problems())

    def test_name_reason_and_date_are_needed(self):
        self.assertEqual(3, len(self.problems(reason="", by="", on="")))
        self.assertEqual(1, len(self.problems(by="[name]")))
        self.assertEqual(1, len(self.problems(on="20/01/2027")))
        self.assertEqual(1, len(self.problems(on="2027-01-21")))

    def test_never_failed_is_not_a_reason(self):
        self.assertIn("not a reason", self.problems(reason="It has never failed")[0])

    def test_an_unknown_id(self):
        self.assertEqual(["T99: not in the inventory"], self.problems(cut_id="T99"))


if __name__ == "__main__":
    unittest.main()

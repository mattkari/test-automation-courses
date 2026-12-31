import tempfile
import unittest
from pathlib import Path

import helpers  # noqa: F401
from check_run import judge, read_results
from compare_runs import split

REPORT = """<testsuite>
  <testcase name="green"/>
  <testcase name="red"><failure message="Expected $36.03">stack</failure></testcase>
  <testcase name="broken"><error>no browser</error></testcase>
  <testcase name="left out"><skipped/></testcase>
</testsuite>"""


def result(name, failed=False):
    return {"name": name, "failed": failed, "message": ""}


class GateTest(unittest.TestCase):
    def test_the_exact_number_passes(self):
        self.assertEqual(0, judge(11, 11)[0])

    def test_too_few_fails(self):
        code, sentence = judge(11, 0)
        self.assertEqual(1, code)
        self.assertIn("TOO FEW", sentence)

    def test_too_many_fails(self):
        code, sentence = judge(11, 12)
        self.assertEqual(1, code)
        self.assertIn("TOO MANY", sentence)

    def test_nothing_is_never_a_pass(self):
        self.assertEqual(1, judge(0, 0)[0])

    def test_a_skipped_scenario_did_not_run_and_a_failed_one_did(self):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "TEST-x.xml"
            path.write_text(REPORT, encoding="utf-8")
            results = read_results(path)
        self.assertEqual(["green", "red", "broken"], [r["name"] for r in results])
        self.assertEqual([False, True, True], [r["failed"] for r in results])
        self.assertEqual("Expected $36.03", results[1]["message"])


class CompareTest(unittest.TestCase):
    def test_every_failure_lands_in_one_list(self):
        selected = [result("a", True), result("b"), result("c", True)]
        whole = [result("a", True), result("b", True), result("c"), result("d", True), result("e")]
        self.assertEqual({"both": ["a"], "missed": ["d"], "changed": ["b"], "only selected": ["c"]},
                         split(selected, whole))


if __name__ == "__main__":
    unittest.main()

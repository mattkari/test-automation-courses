import unittest

import helpers  # noqa: F401
from read_pack import read_feature

FEATURE = '''
@area-cart
Feature: Cart

  # @commented-out
  Background:
    Given a table:
      | a |
      | b |

  @core @R1
  Scenario: First
    Given a text
      """
      Scenario: not a scenario
      """

  @R2 # a comment after the tag
  Scenario Outline: Second <x>
    Then <x>

    Examples:
      | x |
      | 1 |
      | 2 |

    @slow
    Examples:
      | x |
      | 3 |

  Scenario: Third
    Then nothing
'''


class ReadFeatureTest(unittest.TestCase):
    def setUp(self):
        self.scenarios = read_feature(FEATURE)

    def test_an_outline_counts_once_per_example(self):
        self.assertEqual(["First", "Second <x>", "Second <x>", "Second <x>", "Third"],
                         [scenario["name"] for scenario in self.scenarios])

    def test_tags_come_from_feature_scenario_and_examples(self):
        self.assertEqual({"@area-cart", "@core", "@R1"}, self.scenarios[0]["tags"])
        self.assertEqual({"@area-cart", "@R2"}, self.scenarios[1]["tags"])
        self.assertEqual({"@area-cart", "@R2", "@slow"}, self.scenarios[3]["tags"])
        self.assertEqual({"@area-cart"}, self.scenarios[4]["tags"])

    def test_a_rule_stops_the_reader(self):
        with self.assertRaises(ValueError):
            read_feature("Feature: X\n  Rule: Y\n")


if __name__ == "__main__":
    unittest.main()

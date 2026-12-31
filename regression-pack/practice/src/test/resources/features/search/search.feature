@area-search
Feature: Search

  @R03 @core @sanity
  Scenario: Searching for a product name finds the product
    When I search for "Thor Hammer"
    Then "Thor Hammer" is among the results

  @R04
  Scenario: Searching for a full name finds only that product
    When I search for "Thor Hammer"
    Then "Thor Hammer" is the only result

  @R05
  Scenario: A search without a match says so
    When I search for "zzzz"
    Then the shop says that it found nothing for "zzzz"

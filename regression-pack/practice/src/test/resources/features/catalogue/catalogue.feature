@area-catalogue
Feature: Catalogue

  # One outline, two examples. Cucumber runs it twice, so it counts as two scenarios.
  @R06
  Scenario Outline: Sorting by price puts the products in order
    Given I am on the product overview
    When I sort by "<choice>"
    Then the prices go <direction>

    Examples:
      | choice             | direction |
      | Price (Low - High) | up        |
      | Price (High - Low) | down      |

  @R07
  Scenario: The category filter hides other products
    Given I am on the product overview
    When I show only the category "Hammer"
    Then every product has "hammer" in its name

  @R08
  Scenario: The price limit hides more expensive products
    Given I am on the product overview
    When I set the highest price to 40 dollars
    Then no product costs more than 40 dollars

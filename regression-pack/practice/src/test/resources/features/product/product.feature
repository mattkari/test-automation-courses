@area-product
Feature: Product page

  @R09
  Scenario: The product page shows the chosen product and its price
    When I open the product "Combination Pliers"
    Then I see "Combination Pliers" for "14.15"

  @R10
  Scenario: The plus and minus buttons change the quantity
    Given I open the product "Hammer"
    When I press plus twice and minus once
    Then the quantity is 2

  @R11
  Scenario: A product that is out of stock cannot be bought
    When I open the product "Long Nose Pliers"
    Then the product is marked as out of stock
    And it cannot be added to the cart

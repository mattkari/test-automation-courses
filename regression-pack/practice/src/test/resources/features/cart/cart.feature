@area-cart
Feature: Cart

  # Fixed input, fixed answer. The totals are written here, not calculated from the page.
  # The shop's stock is shared, so each scenario takes the first product that is in stock.
  Background:
    Given one of these products is in stock:
      | product     | total for 3 | total for 5 |
      | Pliers      | $36.03      | $60.05      |
      | Hammer      | $37.74      | $62.90      |
      | Claw Hammer | $34.44      | $57.40      |

  @R12
  Scenario: The shop confirms that a product was added
    When I add 1 piece to the cart
    Then the shop says "Product added to shopping cart."

  @R13 @core
  Scenario: The cart total is right for several pieces
    When I add 3 pieces to the cart
    And I open the cart
    Then the cart total is the "total for 3"

  @R14 @core
  Scenario: The line total is right for several pieces
    When I add 3 pieces to the cart
    And I open the cart
    Then the line total is the "total for 3"

  @R15
  Scenario: A new quantity changes the cart total
    Given I add 3 pieces to the cart
    And I open the cart
    When I change the quantity to 5
    Then the cart total is the "total for 5"

  @R16
  Scenario: A removed product leaves the cart
    Given I add 1 piece to the cart
    And I open the cart
    When I remove the product
    Then the cart is empty

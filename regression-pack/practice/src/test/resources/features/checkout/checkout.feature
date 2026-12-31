@area-checkout
Feature: Checkout

  # No scenario here goes past the address. An order would stay in the shared account.
  Background:
    Given one of these products is in stock:
      | product     |
      | Pliers      |
      | Hammer      |
      | Claw Hammer |

  @R17 @core
  Scenario: A visitor must sign in before the address
    Given I add 1 piece to the cart
    And I open the cart
    When I continue to the next step
    Then I am asked to sign in
    And I cannot enter an address yet

  @R18
  Scenario: A customer who is signed in reaches the address with a saved city
    Given I sign in as a customer
    And I add 1 piece to the cart
    And I open the cart
    When I continue to the address
    Then the address already has a city

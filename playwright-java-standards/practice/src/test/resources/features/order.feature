Feature: Orders

  Scenario: Placing an order
    Given a customer is in the shop
    When the customer adds "Notebook" to the basket
    And the customer places the order
    Then the order is confirmed for that customer

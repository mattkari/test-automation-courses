Feature: Basket

  The shop keeps the basket in local storage. Each scenario still starts with an
  empty basket, because each one has its own BrowserContext.

  Background:
    Given a customer is in the shop

  Scenario: A new customer has an empty basket
    Then the basket contains 0 items

  Scenario Outline: Adding "<product>" to the basket
    When the customer adds "<product>" to the basket
    Then the basket contains 1 item

    Examples:
      | product  |
      | Notebook |
      | Pencil   |
      | Backpack |

  @broken
  Scenario: A scenario that fails on purpose, to produce a trace
    Then the basket contains 5 items

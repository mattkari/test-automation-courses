@sanity @sanity-stage2
Feature: Stage 2, do the critical journeys work?

  # The demo shop has no "cases". A contact message plays that part:
  # it is created, gets an ID, and must still be there after a reload.
  @S07 @signed-in
  Scenario: Create and save a case
    When I send a message about "Warranty"
    Then the saved message has an ID and keeps its values after a reload

  # Fixed input, fixed answer. The totals are written here, not calculated from
  # the page. The demo shop's stock is shared with everyone, so the test finds a
  # product that is in stock instead of hoping that one product always is.
  @S08 @signed-in
  Scenario: Calculate a price
    Given one of these products is in stock:
      | product            | unit price | total for 3 |
      | Pliers             | $12.01     | $36.03      |
      | Claw Hammer        | $11.48     | $34.44      |
      | Combination Pliers | $14.15     | $42.45      |
    When I put 3 of that product in the cart
    Then the unit price and the cart total match the table

  # Broken on purpose. Lesson 9 asks you to find out why, fix it and
  # take it out of quarantine.
  @S06 @quarantine
  Scenario: Search and open a record
    When I search for "Thor Hammer"
    Then only "Thor Hammer" is listed

Feature: Pricing

  # Fixed input, fixed answer. The totals are written here, not calculated from
  # the page. The demo shop's stock is shared with everyone, so the test finds a
  # product that is in stock instead of hoping that one product always is.
  @regression @sanity @sanity-stage2 @S08 @signed-in
  Scenario: Calculate a price
    Given one of these products is in stock:
      | product            | unit price | total for 3 |
      | Pliers             | $12.01     | $36.03      |
      | Claw Hammer        | $11.48     | $34.44      |
      | Combination Pliers | $14.15     | $42.45      |
    When I put 3 of that product in the cart
    Then the unit price and the cart total match the table

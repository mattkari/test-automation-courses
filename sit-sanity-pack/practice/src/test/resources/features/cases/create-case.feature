Feature: Create a case

  # The demo shop has no "cases". A contact message plays that part:
  # it is created, gets an ID, and must still be there after a reload.
  @regression @sanity @sanity-stage2 @S07 @signed-in
  Scenario: Create and save a case
    When I send a message about "Warranty"
    Then the saved message has an ID and keeps its values after a reload

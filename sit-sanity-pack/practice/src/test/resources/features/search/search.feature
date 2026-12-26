Feature: Search

  # Broken on purpose. Lesson 9 asks you to find out why, fix it and
  # take it out of quarantine.
  @regression @sanity @sanity-stage2 @S06 @quarantine
  Scenario: Search and open a record
    When I search for "Thor Hammer"
    Then only "Thor Hammer" is listed

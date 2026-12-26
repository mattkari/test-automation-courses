@sanity @sanity-stage1
Feature: Stage 1, can we trust this deployment?

  @S01
  Scenario: The correct build is deployed
    Then the deployed version is the expected version

  @S02
  Scenario: The application loads
    When I open the landing page
    Then the landing page shows products
    And no server errors or unexpected console errors occurred

  @S03
  Scenario: A customer can sign in
    When I sign in through the login page
    Then I am signed in as the expected customer

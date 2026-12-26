Feature: Deployment checks

  These exist only for the sanity pack, so they have a file of their own.

  @sanity @sanity-stage1 @S01
  Scenario: The correct build is deployed
    Then the deployed version is the expected version

  @sanity @sanity-stage1 @S02
  Scenario: The application loads
    When I open the landing page
    Then the landing page shows products
    And no server errors or unexpected console errors occurred

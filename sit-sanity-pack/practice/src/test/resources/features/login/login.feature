Feature: Login

  @regression @sanity @sanity-stage1 @S03
  Scenario: A customer can sign in
    When I sign in through the login page
    Then I am signed in as the expected customer

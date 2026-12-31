@area-account
Feature: Account

  @R19 @core @sanity
  Scenario: A customer signs in and sees their own name
    When I sign in as a customer
    Then the menu shows the name "Jane Doe"

  @R20
  Scenario: A visitor cannot open the account page
    When I open the account page
    Then I am asked to sign in

  @R21
  Scenario: After signing out, the account page needs a new sign-in
    Given I sign in as a customer
    When I sign out
    And I open the account page
    Then I am asked to sign in

  @R22
  Scenario: The profile shows the first and last name in the right fields
    Given I sign in as a customer
    When I open my profile
    Then the first name is "Jane" and the last name is "Doe"

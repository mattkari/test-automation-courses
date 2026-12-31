@area-navigation
Feature: Navigation

  @R01
  Scenario: The Home link opens the product overview
    Given I am on the contact page
    When I follow the Home link
    Then I see the product overview

  @R02 @sanity
  Scenario: The category menu opens the chosen category
    Given I am on the product overview
    When I choose the category "Power Tools" in the menu
    Then the page shows the category "Power Tools" with "Belt Sander"

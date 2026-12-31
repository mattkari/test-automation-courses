@area-contact
Feature: Contact form

  @R23
  Scenario: A message that is too short is refused
    Given I am on the contact page
    When I send the message "too short"
    Then the form says "Message must be minimal 50 characters"

  @R24
  Scenario: The subject list offers only real subjects
    When I am on the contact page
    Then I can choose from these subjects:
      | Customer service   |
      | Webmaster          |
      | Return             |
      | Payments           |
      | Warranty           |
      | Status of my order |

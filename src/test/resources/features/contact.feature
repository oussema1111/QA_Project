Feature: Contact Us form

  As a site visitor
  I want to submit the contact form
  So that I can send feedback or ask questions

  Background:
    Given the user is on the home page

  Scenario: Successful contact form submission (happy path)
    When the user opens the Contact Us page
    And the user fills the contact form with name "Alice" email "alice@example.com" subject "Question" message "This is a test" and attaches file "src/test/resources/testfiles/njarbou.txt"
    And the user submits the contact form
    Then a success message should be visible

  Scenario: Invalid contact - missing required field (empty message)
    When the user opens the Contact Us page
    And the user fills the contact form with name "Bob" email "bob@example.com" subject "Question" message "" and attaches file ""
    And the user submits the contact form
    Then a validation or error message should be visible

  Scenario: Invalid contact - bad email format
    When the user opens the Contact Us page
    And the user fills the contact form with name "Oussema" email "email ghalet" subject "teebt" message "jo3t" and attaches file ""
    And the user submits the contact form
    Then a validation or error message should be visible

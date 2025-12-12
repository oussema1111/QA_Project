Feature: User authentication

  Scenario Outline: Successful and failed login attempts
    Given the user is on the home page
    When the user clicks the "Signup / Login" link
    And the user logs in with email "<email>" and password "<password>"
    Then the login result should be "<result>"

    Examples:
      # valid case
      | email                | password | result  |
      | oussema.rouissi@gmail.com | oussema   | success |
      # invalid cases
      | wrong@example.com    | 111111   | failure |
      | oussema.rouissi@gmail.com | wrongpw  | failure |

Feature: Shopping cart operations

  As a shopper
  I want to add and remove items from the cart
  So that I can manage my intended purchases

  Background:
    Given the user is on the home page

  Scenario: Add items to cart and verify cart contents (happy path)
    When the user adds the first product on the listing to the cart
    And the user goes to the cart page
    Then the cart should contain at least 1 item
    And the cart total should be greater than 0

  Scenario: Try to checkout without login (invalid)
    Given the user has an empty cart
    When the user attempts to proceed to checkout
    Then the site should ask the user to login or signup

  Scenario: Remove items from cart and verify empty cart (invalid)
    When the user adds the first product on the listing to the cart
    And the user goes to the cart page
    And the user removes all items from the cart
    Then the cart should be empty

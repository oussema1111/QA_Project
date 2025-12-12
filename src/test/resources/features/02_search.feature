Feature: Product Search

  As a user
  I want to search for products
  So that I can find what I am looking for

  Scenario: Valid search (happy path)
    Given the user is on the products page
    When the user enters "dress" in the search bar
    And clicks the search button
    Then products related to "dress" should appear

  Scenario: Invalid search - empty search
    Given the user is on the products page
    When the user enters "" in the search bar
    And clicks the search button
    Then an error message should appear saying "Please enter product name"

  Scenario: Invalid search - nonexistent product
    Given the user is on the products page
    When the user enters "xyzabc123" in the search bar
    And clicks the search button
    Then an error message should appear saying "No products found"

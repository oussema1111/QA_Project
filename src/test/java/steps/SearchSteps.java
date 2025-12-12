package steps;

import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import pages.HomePage;
import pages.SearchResultsPage;
import utils.DriverFactory;

public class SearchSteps {

    private WebDriver driver = DriverFactory.getDriver();
    private HomePage homePage = new HomePage(driver);
    private SearchResultsPage resultsPage = new SearchResultsPage(driver);

    @Given("the user is on the products page")
    public void user_is_on_products_page() {
        driver.get("https://automationexercise.com/products");
    }

    @When("the user enters {string} in the search bar")
    public void user_enters_in_search_bar(String productName) {
        homePage.enterSearchText(productName);
    }

    @When("clicks the search button")
    public void clicks_the_search_button() {
        homePage.clickSearchButton();
    }

    @Then("products related to {string} should appear")
    public void products_related_to_should_appear(String productName) {
        resultsPage.verifyResultsVisible(productName);
    }

    @Then("an error message should appear saying {string}")
    public void error_message_should_appear(String message) {
        resultsPage.verifyErrorMessage(message);
    }
}

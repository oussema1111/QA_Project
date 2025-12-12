package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

import static org.junit.Assert.*;

public class SearchResultsPage extends BasePage {

    private By productList = By.cssSelector(".features_items .product-image-wrapper");
    private By productTitles = By.cssSelector(".features_items .productinfo p");
    private By noResultsMessage = By.cssSelector(".features_items");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    // Valid search: products must appear and contain searched text
    public void verifyResultsVisible(String expectedText) {
        List<WebElement> products = driver.findElements(productList);

        assertTrue("Expected products, but none were found!", products.size() > 0);

        List<WebElement> titles = driver.findElements(productTitles);

        boolean matchFound = titles.stream()
                .anyMatch(title -> title.getText().toLowerCase().contains(expectedText.toLowerCase()));

        assertTrue("No product title contains the searched text: " + expectedText, matchFound);
    }

    // Invalid search: "No products found"
    public void verifyErrorMessage(String message) {
        WebElement noResultArea = waitForElement(noResultsMessage);

        assertTrue("Expected error message not found!",
                noResultArea.getText().toLowerCase().contains(message.toLowerCase()));
    }
}

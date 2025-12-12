package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private By searchInput = By.id("search_product");
    private By searchButton = By.id("submit_search");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void enterSearchText(String text) {
        type(searchInput, text);
    }

    public void clickSearchButton() {
        click(searchButton);
    }
}

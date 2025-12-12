package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.ReportUtils;

import java.util.List;

import static org.junit.Assert.*;

public class CartPage extends BasePage {

    // Generic selectors — robust but may be adjusted if site HTML changes
    private By productListOnHome = By.cssSelector(".features_items .product-image-wrapper"); // product cards
    private By addToCartButtonWithinProduct = By.xpath(".//a[contains(., 'Add to cart') or contains(@class,'add-to-cart')]");
    private By viewCartLink = By.xpath("//a[contains(., 'Cart') or @href='/view_cart' or contains(@href,'view_cart')]");
    private By cartItemsRows = By.cssSelector("#cart_info_table tbody tr"); // rows inside cart table
    private By cartTotal = By.cssSelector(".cart_total_price, .cart_price"); // try a couple options
    private By proceedToCheckoutBtn = By.xpath("//a[contains(., 'Proceed To Checkout') or contains(., 'Checkout')]");
    private By loginOrSignupPrompt = By.xpath("//*[contains(., 'Login to your account') or contains(., 'you must be logged in') or contains(., 'Signup / Login')]");
    private By removeItemButtons = By.cssSelector(".cart_quantity_delete");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void addFirstProductToCart() {
        // 1) Wait for at least one product card to be present
        List<WebElement> products = wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(productListOnHome, 0));
        if (products == null || products.isEmpty()) {
            String path = ReportUtils.captureScreenshotAndAttach(driver, "NoProductsFound");
            throw new RuntimeException("No products found on home page to add. Screenshot: " + path);
        }

        WebElement first = products.get(0);

        // 2) Scroll the product into view (helps with hidden overlays)
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", first);

        // 3) Hover the element to reveal overlay buttons (Add to cart often appears on hover)
        try {
            Actions actions = new Actions(driver);
            actions.moveToElement(first).pause(java.time.Duration.ofMillis(400)).perform();
        } catch (Exception e) {
            // if hover fails, continue — JS fallback may still work
        }

        // 4) Try to find the add-to-cart button *inside* the hovered product card (relative lookup)
        WebElement addBtn = null;
        try {
            addBtn = first.findElement(addToCartButtonWithinProduct); // your relative locator
        } catch (Exception e) {
            // 4b) fallback: look for a visible "Add to cart" button on page
            try {
                addBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'add to cart') or contains(@class,'add-to-cart')][1]")));
            } catch (Exception ignored) {}
        }

        if (addBtn == null) {
            String path = ReportUtils.captureScreenshotAndAttach(driver, "AddButton_NotFound");
            throw new RuntimeException("Add to cart button not found. Screenshot: " + path);
        }

        // 5) Click the button — normal click first, JS fallback if it fails
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addBtn)).click();
        } catch (Exception clickEx) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addBtn);
            } catch (Exception jsEx) {
                String path = ReportUtils.captureScreenshotAndAttach(driver, "AddButton_ClickFailed");
                throw new RuntimeException("Failed to click Add to cart button. Screenshot: " + path, jsEx);
            }
        }

        // 6) Handle modal/pop-up that appears after adding to cart
        try {
            // try a few possible selectors for Continue / View Cart
            By continueBtn = By.xpath("//button[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'continue shopping') or contains(., 'Continue Shopping')]");
            WebElement cont = wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
            cont.click();
        } catch (Exception ignored) {
            try {
                By modalClose = By.xpath("//button[contains(@class,'close') or contains(., 'Continue')]");
                WebElement close = driver.findElement(modalClose);
                if (close.isDisplayed()) close.click();
            } catch (Exception ignored2) {
                // modal might not be present — ok to continue
            }
        }

        // 7) short explicit pause to allow cart update (prefer explicit wait for cart counter if available)
        try { Thread.sleep(400); } catch (InterruptedException ignored) {}
    }

    public void goToCart() {
        // prefer explicit 'Cart' link, fallback to visiting direct url
        try {
            WebElement cartLink = waitForElement(viewCartLink);
            cartLink.click();
        } catch (Exception e) {
            // fallback: navigate directly (site path used by automationexercise)
            driver.get("https://automationexercise.com/view_cart");
        }
    }

    public int getCartItemCount() {
        try {
            List<WebElement> rows = driver.findElements(cartItemsRows);
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public double getCartTotalValue() {
        try {
            // Try to find an element that looks like total price
            WebElement total = driver.findElement(cartTotal);
            String txt = total.getText().replaceAll("[^0-9.,]", "").trim();
            txt = txt.replace(",", "."); // unify decimal separator
            if (txt.isEmpty()) return 0.0;
            return Double.parseDouble(txt);
        } catch (Exception e) {
            return 0.0;
        }
    }

    public void proceedToCheckout() {
        try {
            WebElement btn = waitForElement(proceedToCheckoutBtn);
            btn.click();
        } catch (Exception e) {
            // fallback: try visiting checkout page directly
            driver.get("https://automationexercise.com/checkout");
        }
    }

    public boolean isLoginOrSignupPromptVisible() {
        try {
            return driver.findElements(loginOrSignupPrompt).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public void removeAllItemsFromCart() {
        List<WebElement> deletes = driver.findElements(removeItemButtons);
        for (WebElement d : deletes) {
            try {
                d.click();
            } catch (Exception ignored) {}
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(), 'Cart is empty')]")));
    }

    public boolean isCartEmpty() {
        return getCartItemCount() == 0;
    }
}

package steps;

import io.cucumber.java.en.*;
import org.junit.Assert;
import pages.CartPage;
import utils.DriverFactory;
import utils.ReportUtils;

public class CartSteps {

    private CartPage cartPage = new CartPage(DriverFactory.getDriver());

    @When("the user adds the first product on the listing to the cart")
    public void add_first_product_to_cart() {
        ReportUtils.info("Adding first product to cart");


        cartPage.addFirstProductToCart();

        // handle modal that may appear: try clicking 'Continue Shopping' or 'View Cart' is optional
        // small wait to allow cart update (explicit waits are in page methods when needed)
    }

    @When("the user goes to the cart page")
    public void go_to_cart_page() {
        ReportUtils.info("Navigating to cart page");
        cartPage.goToCart();
    }

    @Then("the cart should contain at least 1 item")
    public void cart_should_have_at_least_one_item() {
        int count = cartPage.getCartItemCount();
        ReportUtils.info("Cart contains " + count + " items");
        Assert.assertTrue("Cart is expected to have at least 1 item", count > 0);
        ReportUtils.pass("Cart contains items as expected");
    }

    @Then("the cart total should be greater than 0")
    public void cart_total_should_be_positive() {
        double total = cartPage.getCartTotalValue();
        ReportUtils.info("Cart total value: " + total);
        Assert.assertTrue("Cart total should be > 0", total > 0.0);
        ReportUtils.pass("Cart total is positive");
    }

    @Given("the user has an empty cart")
    public void user_has_empty_cart() {
        // Ensure cart is empty: go to cart and remove items if present
        cartPage.goToCart();
        if (!cartPage.isCartEmpty()) {
            ReportUtils.info("Removing existing items to ensure empty cart");
            cartPage.removeAllItemsFromCart();
        }
        Assert.assertTrue("Cart should be empty for this precondition", cartPage.isCartEmpty());
        ReportUtils.pass("Cart is empty");
    }

    @When("the user attempts to proceed to checkout")
    public void user_attempts_checkout() {
        ReportUtils.info("Attempting to proceed to checkout");
        cartPage.proceedToCheckout();
    }

    @Then("the site should ask the user to login or signup")
    public void site_should_ask_login_or_signup() {
        boolean prompt = cartPage.isLoginOrSignupPromptVisible();
        if (!prompt) {
            // attach screenshot for debugging
            ReportUtils.captureScreenshotAndAttach(DriverFactory.getDriver(), "Checkout_NoLoginPrompt");
        }
        Assert.assertTrue("Expected login/signup prompt when trying to checkout while not logged in", prompt);
        ReportUtils.pass("Login/signup prompt displayed as expected");
    }

    @When("the user removes all items from the cart")
    public void user_removes_all_items_from_cart() {
        ReportUtils.info("Removing all items from cart");
        cartPage.removeAllItemsFromCart();
    }

    @Then("the cart should be empty")
    public void verify_cart_is_empty() {
        boolean empty = cartPage.isCartEmpty();
        ReportUtils.info("Cart empty: " + empty);
        Assert.assertTrue("Cart should be empty", empty);
        ReportUtils.pass("Cart is empty as expected");
    }
}

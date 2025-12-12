package steps;

import io.cucumber.java.en.*;
import org.junit.Assert;
import pages.HomePage;
import pages.LoginPage;
import utils.DriverFactory;
import utils.ReportUtils;

public class LoginSteps {

    private HomePage home = new HomePage(DriverFactory.getDriver());
    private LoginPage loginPage = new LoginPage(DriverFactory.getDriver());

    @Given("the user is on the home page")
    public void user_on_homepage() {
        DriverFactory.getDriver().get("https://automationexercise.com/");
        ReportUtils.info("Opened automationexercise homepage");
    }

    @When("the user clicks the {string} link")
    public void user_clicks_signup_login(String linkText) {
        ReportUtils.info("Navigating to Login page via link: " + linkText);
        loginPage.goToLogin();
    }

    @When("the user logs in with email {string} and password {string}")
    public void user_logs_in(String email, String password) {
        ReportUtils.info("Attempting login with email: " + email);
        loginPage.login(email, password);
    }

    @Then("the login result should be {string}")
    public void verify_login_result(String result) {
        if ("success".equalsIgnoreCase(result)) {
            boolean logged = loginPage.isLoggedIn();
            if (!logged) {
                ReportUtils.fail("Expected to be logged in but was not.");
                ReportUtils.captureScreenshotAndAttach(DriverFactory.getDriver(), "LoginUnexpectedFailure");
            }
            Assert.assertTrue("User should be logged in", logged);
            ReportUtils.pass("User logged in successfully");
        } else {
            boolean errorVisible = loginPage.isLoginErrorVisible();
            if (!errorVisible) {
                ReportUtils.fail("Expected login error but it was not visible");
                ReportUtils.captureScreenshotAndAttach(DriverFactory.getDriver(), "LoginErrorMissing");
            }
            Assert.assertTrue("Login error should be visible", errorVisible);
            ReportUtils.pass("Login error displayed as expected");
        }
    }
}

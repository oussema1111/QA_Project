package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.Assert.*;

public class LoginPage extends BasePage {

    private By signupLoginLink = By.linkText("Signup / Login");
    private By loginEmailInput = By.xpath("//input[@data-qa='login-email']");
    private By loginPasswordInput = By.xpath("//input[@data-qa='login-password']");
    private By loginButton = By.xpath("//button[@data-qa='login-button']");
    private By loggedInAs = By.xpath("//a[contains(text(),'Logged in as')]");
    private By loginError = By.xpath("//*[contains(text(),'Your email or password is incorrect!')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void goToLogin() {
        click(signupLoginLink);
    }

    public void login(String email, String password) {
        type(loginEmailInput, email);
        type(loginPasswordInput, password);
        click(loginButton);
    }

    public boolean isLoggedIn() {
        try {
            return waitForElement(loggedInAs).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLoginErrorVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(loginError));
        return true ;
        } catch (Exception e) {
            return false;
        }
    }
}

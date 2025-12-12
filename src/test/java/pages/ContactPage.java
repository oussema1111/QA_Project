package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.File;

public class ContactPage extends BasePage {

    // Flexible locators / fallbacks
    private By contactLink = By.xpath("//a[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'contact')]");
    private By nameInput = By.name("name");
    private By emailInput = By.name("email");
    private By subjectInput = By.name("subject");
    private By messageTextarea = By.id("message"); // fallback if textarea has id "message"
    private By fileUploadInput = By.xpath("//input[@type='file']");
    private By submitButton = By.xpath("//input[@type='submit' or //button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'submit')]]");
    // Success / error messages - check presence of keywords
    private By successMessageArea = By.xpath("//*[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'success') or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'successfully')]");
    private By anyErrorArea = By.xpath("//*[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'error') or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'please') or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'required')]");

    public ContactPage(WebDriver driver) {
        super(driver);
    }

    public void openContactPage() {
        try {
            WebElement link = waitForElement(contactLink);
            link.click();
        } catch (TimeoutException e) {
            // fallback: direct URL (site standard)
            driver.get("https://automationexercise.com/contact_us");
        }
    }

    public void fillContactForm(String name, String email, String subject, String message, String filePath) {
        // name
        if (name != null) {
            try { type(nameInput, name); } catch (Exception e) {}
        }
        // email
        if (email != null) {
            try { type(emailInput, email); } catch (Exception e) {}
        }
        // subject
        if (subject != null) {
            try { type(subjectInput, subject); } catch (Exception e) {}
        }
        // message
        if (message != null) {
            try {
                // some forms use textarea with name 'message'
                try {
                    WebElement area = waitForElement(messageTextarea);
                    area.clear();
                    area.sendKeys(message);
                } catch (Exception ex) {
                    // fallback to locating textarea by name
                    WebElement area2 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("message")));
                    area2.clear();
                    area2.sendKeys(message);
                }
            } catch (Exception e) {
                // ignore — step will catch missing message later
            }
        }

        // file upload (optional)
        if (filePath != null && !filePath.trim().isEmpty()) {
            File f = new File(filePath);
            if (!f.exists()) {
                throw new RuntimeException("Attachment file not found: " + filePath);
            }
            try {
                WebElement upload = wait.until(ExpectedConditions.presenceOfElementLocated(fileUploadInput));
                // send absolute path
                upload.sendKeys(f.getAbsolutePath());
            } catch (Exception e) {
                // ignore or log; some sites may use custom upload controls
            }
        }
    }

    public void submitContactForm() {
        try {
            WebElement submit = wait.until(ExpectedConditions.elementToBeClickable(submitButton));
            submit.click();
        } catch (Exception e) {
            // last resort: try pressing ENTER on message textarea
            try {
                WebElement area = driver.findElement(messageTextarea);
                area.sendKeys(Keys.ENTER);
            } catch (Exception ex) {
                throw new RuntimeException("Could not submit contact form", ex);
            }
        }
        try {

            Alert alert = wait.until(ExpectedConditions.alertIsPresent());

            alert.accept(); // press OK
        } catch (TimeoutException te) {
            // no alert appeared within 5s — continue silently
        } catch (Exception e) {
            // something unexpected happened while handling the alert — capture and rethrow for visibility
            String path = utils.ReportUtils.captureScreenshotAndAttach(driver, "Contact_AlertHandlingError");
            throw new RuntimeException("Error while handling alert after contact submit. Screenshot: " + path, e);
        }
    }

    public boolean isSuccessMessageVisible() {
        try {
            WebElement area = wait.until(ExpectedConditions.visibilityOfElementLocated(successMessageArea));
            String txt = area.getText().trim();
            return !txt.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isValidationOrErrorVisible() {
        try {
            WebElement area = wait.until(ExpectedConditions.visibilityOfElementLocated(anyErrorArea));
            String txt = area.getText().trim();
            return !txt.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}

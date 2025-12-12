package steps;

import io.cucumber.java.en.*;
import org.junit.Assert;
import pages.ContactPage;
import utils.DriverFactory;
import utils.ReportUtils;

public class ContactSteps {

    private ContactPage contactPage = new ContactPage(DriverFactory.getDriver());

    @When("the user opens the Contact Us page")
    public void open_contact_us() {
        ReportUtils.info("Navigating to Contact Us page");
        contactPage.openContactPage();
    }

    @When("the user fills the contact form with name {string} email {string} subject {string} message {string} and attaches file {string}")
    public void fill_contact_form(String name, String email, String subject, String message, String filePath) {
        ReportUtils.info("Filling contact form: name=" + name + ", email=" + email + ", subject=" + subject);
        try {
            contactPage.fillContactForm(name, email, subject, message, filePath);
            ReportUtils.pass("Contact form fields populated");
        } catch (Exception e) {
            ReportUtils.fail("Failed to populate contact form: " + e.getMessage());
            ReportUtils.captureScreenshotAndAttach(DriverFactory.getDriver(), "Contact_FillFailed");
            throw e;
        }
    }

    @When("the user submits the contact form")
    public void submit_contact_form() {
        ReportUtils.info("Submitting contact form");
        contactPage.submitContactForm();
    }

    @Then("a success message should be visible")
    public void verify_success_message() {
        boolean ok = contactPage.isSuccessMessageVisible();
        if (!ok) {
            ReportUtils.fail("Success message not visible after submitting contact form");
            ReportUtils.captureScreenshotAndAttach(DriverFactory.getDriver(), "Contact_NoSuccess");
        }
        Assert.assertTrue("Expected success message to be visible", ok);
        ReportUtils.pass("Success message appeared");
    }

    @Then("a validation or error message should be visible")
    public void verify_validation_or_error() {
        boolean ok = contactPage.isValidationOrErrorVisible();
        if (!ok) {
            ReportUtils.fail("No validation or error message found after submitting invalid contact form");
            ReportUtils.captureScreenshotAndAttach(DriverFactory.getDriver(), "Contact_NoValidation");
        }
        Assert.assertTrue("Expected validation or error message", ok);
        ReportUtils.pass("Validation or error message appeared as expected");
    }
}

package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Hooks {

    private static ExtentReports extent = ExtentManager.getExtentReports();

    @Before
    public void setUp(Scenario scenario) {
        // initialize browser
        DriverFactory.getDriver();

        // create extent test and expose it via ExtentTestManager
        ExtentTest test = extent.createTest(scenario.getName());
        ExtentTestManager.setTest(test);
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                // take screenshot (file) and attach to Extent report
                File src = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.FILE);

                String screenshotsDir = "target/screenshots";
                Files.createDirectories(Paths.get(screenshotsDir)); // ensure dir exists

                String safeName = scenario.getName().replaceAll("[^a-zA-Z0-9\\._-]", "_");
                String path = screenshotsDir + File.separator + safeName + "_" + System.currentTimeMillis() + ".png";
                File dest = new File(path);

                Files.copy(src.toPath(), dest.toPath());

                // attach to extent using ExtentTestManager
                ExtentTestManager.getTest().fail("Scenario failed",
                        MediaEntityBuilder.createScreenCaptureFromPath(dest.getAbsolutePath()).build());

                // also attach screenshot to Cucumber
                byte[] screenshotBytes = Files.readAllBytes(dest.toPath());
                scenario.attach(screenshotBytes, "image/png", "Failed Screenshot");
            } else {
                ExtentTestManager.getTest().pass("Scenario passed");
            }
        } catch (IOException e) {
            if (ExtentTestManager.getTest() != null) {
                ExtentTestManager.getTest().warning("Could not capture screenshot: " + e.getMessage());
            }
        } finally {
            // flush extent (important to write results)
            extent.flush();

            // quit driver
            DriverFactory.quitDriver();
        }
    }
}

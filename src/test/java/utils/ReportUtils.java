package utils;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ReportUtils {

    // log plain info
    public static void info(String message) {
        if (ExtentTestManager.getTest() != null) {
            ExtentTestManager.getTest().log(Status.INFO, message);
        }
    }

    // log pass
    public static void pass(String message) {
        if (ExtentTestManager.getTest() != null) {
            ExtentTestManager.getTest().pass(message);
        }
    }

    // log fail with optional attachment
    public static void fail(String message) {
        if (ExtentTestManager.getTest() != null) {
            ExtentTestManager.getTest().fail(message);
        }
    }

    // capture screenshot and attach to extent; returns saved path (or null)
    public static String captureScreenshotAndAttach(WebDriver driver, String name) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String screenshotsDir = "target/screenshots";
            Files.createDirectories(Paths.get(screenshotsDir));

            String safeName = name.replaceAll("[^a-zA-Z0-9\\._-]", "_");
            String path = screenshotsDir + File.separator + safeName + "_" + System.currentTimeMillis() + ".png";
            File dest = new File(path);
            Files.copy(src.toPath(), dest.toPath());

            if (ExtentTestManager.getTest() != null) {
                ExtentTestManager.getTest().info("Screenshot:",
                        MediaEntityBuilder.createScreenCaptureFromPath(dest.getAbsolutePath()).build());
            }
            return dest.getAbsolutePath();
        } catch (IOException e) {
            if (ExtentTestManager.getTest() != null) {
                ExtentTestManager.getTest().warning("Failed to capture screenshot: " + e.getMessage());
            }
            return null;
        }
    }
}

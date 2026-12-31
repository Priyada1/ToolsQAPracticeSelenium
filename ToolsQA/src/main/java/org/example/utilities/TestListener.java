package org.example.utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.example.base.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {
    // Shared ExtentReports instance
    private static ExtentReports extent = ExtentManager.getInstance();

    // ThreadLocal ensures each test runs in its own thread (for parallel execution)
    private static ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    // Triggered when a test starts
    @Override
    public void onTestStart(ITestResult result) {
        // Create a test entry in Extent Reports with the test method name
        ExtentTest test = extent.createTest(result.getMethod().getMethodName());
        testThread.set(test); // Store in ThreadLocal
    }

    // Triggered when a test passes
    @Override
    public void onTestSuccess(ITestResult result) {
        testThread.get().log(Status.PASS, "Test Passed ✅");
    }

    // Triggered when a test fails
    @Override
    public void onTestFailure(ITestResult result) {
        testThread.get().log(Status.FAIL, "Test Failed ❌: " + result.getThrowable());
        attachScreenshot();
    }

    // Adds a screenshot of the current page to the report
    private void attachScreenshot() {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            return; // this test has no browser open in this thread
        }
        try {
            // Base64 keeps the image inside the HTML file, so the report can be shared as one file
            String image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            testThread.get().fail("Screenshot on failure",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(image).build());
        } catch (WebDriverException e) {
            // e.g. an open alert or a closed browser. The test error is already in the report
            testThread.get().log(Status.WARNING, "Could not take screenshot: " + e.getMessage());
        }
    }

    // Triggered when a test is skipped
    @Override
    public void onTestSkipped(ITestResult result) {
        testThread.get().log(Status.SKIP, "Test Skipped ⚠️");
    }

    // Triggered when all tests are finished
    @Override
    public void onFinish(ITestContext context) {
        extent.flush(); // Generate the final report
    }
}


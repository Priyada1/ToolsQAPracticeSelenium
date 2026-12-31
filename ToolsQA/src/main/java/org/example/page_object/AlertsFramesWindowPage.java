package org.example.page_object;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AlertsFramesWindowPage {
    private WebDriver driver;
    private WebDriverWait explicitWait;

    public AlertsFramesWindowPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        explicitWait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    //Alerts
    @FindBy(xpath = "//div[@class='header-text' and text() ='Alerts, Frame & Windows']")
    private WebElement alertsWindowsFrame;

    @FindBy(xpath = "//span[@class='text' and text() ='Alerts']")
    private WebElement alerts;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Alerts']")
    private WebElement alertsPageHeading;

    @FindBy(id = "alertButton")
    private WebElement alertButton;

    @FindBy(id = "timerAlertButton")
    private WebElement timerAlertButton;

    @FindBy(id = "confirmButton")
    private WebElement confirmAlert;

    @FindBy(id = "confirmResult")
    private WebElement confirmResult;

    @FindBy(id = "promtButton")
    private WebElement promtButton;

    public void selectAlertsFrameWindow() {
        // Clicking an open menu closes it, so click only when it is closed
        if (!alerts.isDisplayed()) {
            alertsWindowsFrame.click();
        }
        explicitWait.until(ExpectedConditions.visibilityOf(alerts));
    }

    public void clickOnAlerts() {
        alerts.click();
    }

    public String getAlertsHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(alertsPageHeading)).getText().trim();
    }

    public void validateNormalAlertButton() {
        alertButton.click();
        Alert alert = explicitWait.until(ExpectedConditions.alertIsPresent());
              /* it is doing two things in one:
        Waiting: It waits for the alert to appear.
        Switching: Once the alert is present, it automatically switches the WebDriver's context to that alert and returns the Alert object.
        Alert alert = driver.switchTo().alert();
        */
        System.out.println(alert.getText());
        alert.accept();
        // Verify that the alert is gone.
        explicitWait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
        System.out.println("Alert Handled successfully");
    }

    public void validateAlertButtonWhichTakesFiveMinute() {
        timerAlertButton.click();
        Alert alert = explicitWait.until(ExpectedConditions.alertIsPresent());
        System.out.println(alert.getText());
        alert.dismiss();
        explicitWait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
        System.out.println("timer Alert handeld successfully");
    }

    public String acceptConfirmAlert() {
        confirmAlert.click();
        Alert alert = explicitWait.until(ExpectedConditions.alertIsPresent());
        /* is doing two things in one:
        Waiting: It waits for the alert to appear.
        Switching: Once the alert is present, it automatically switches the WebDriver's context to that alert and returns the Alert object.
        Alert alert = driver.switchTo().alert();
        */
        System.out.println(alert.getText());
        alert.accept();
        explicitWait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
        return confirmResult.getText();
    }

    public String dismissConfirmAlert() {
        confirmAlert.click();
        Alert alert2 = explicitWait.until(ExpectedConditions.alertIsPresent());
        System.out.println(alert2.getText());
        //dismiss alert
        alert2.dismiss();
        explicitWait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
        /*
        How alertIsPresent() Works: Internally, when WebDriverWait executes ExpectedConditions.alertIsPresent(),
        it doesn't just check a boolean flag. It actively tries to switch the WebDriver's focus to the alert. If
        an alert is found, it returns the Alert object, effectively performing the driver.switchTo().alert() operation
         behind the scenes. If no alert is found within the specified timeout period, it throws a TimeoutException.
         */
        return confirmResult.getText();
    }

    public String enterNameInPromptAlert(String name) {
        promtButton.click();
        Alert alert = explicitWait.until(ExpectedConditions.alertIsPresent());
        alert.sendKeys(name);
        alert.accept();
        explicitWait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
        WebElement promptResult = driver.findElement(By.id("promptResult"));
        return promptResult.getText();
    }

    //Nested Frames
    @FindBy(xpath = "//span[@class='text' and text() ='Nested Frames']")
    private WebElement nestedFrame;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Nested Frames']")
    private WebElement nestedFramePageHeading;

    public void clickOnNestedFrames() {
        nestedFrame.click();
    }

    public String getNestedFramesHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(nestedFramePageHeading)).getText().trim();
    }

    public String getNestedFramesDescription() {
        return driver.findElement(By.xpath("//*[@id='framesWrapper']/div[contains(text(), 'Sample Nested Iframe page.')]")).getText();
    }

    public String getParentFrameText() {
        driver.switchTo().frame("frame1");
        String text = driver.findElement(By.tagName("body")).getText().trim();
        driver.switchTo().defaultContent();
        return text;
    }

    public String getChildFrameText() {
        driver.switchTo().frame("frame1");
        // 1. Find the iframe inside the parent frame
        WebElement iframeElement = driver.findElement(By.xpath("//iframe[@srcdoc='<p>Child Iframe</p>']"));

        // 2. Switch to the child iframe
        driver.switchTo().frame(iframeElement);
        String text = driver.findElement(By.tagName("p")).getText();

        // 3. Come back to the main page
        driver.switchTo().defaultContent();
        return text;
    }
}

package test_classes;

import org.example.base.BaseClass;
import org.example.page_object.AlertsFramesWindowPage;
import org.example.page_object.ToolQALoginPage;
import org.example.utilities.ReadConfig;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.apache.poi.ss.formula.CollaboratingWorkbooksEnvironment.setup;

public class ToolsQaAlertFrameWindowTest extends BaseClass {
    ReadConfig config;
    String userName;
    String password;
    ToolQALoginPage loginPage;
    AlertsFramesWindowPage alertsFramesWindowPage;
    @BeforeClass
    public void setUp() {
        config = new ReadConfig();
        userName = config.getUserName();
        password = config.getPassword();
        setup();
        loginPage = new ToolQALoginPage(getDriver());
        loginPage.enterUsername(userName);
        loginPage.enterPassword(password);
        loginPage.clickLoginBtn();
        loginPage.waitUntilLoggedIn();
    }


    // Do not add timeOut or invocationTimeOut here: TestNG then runs the method in a new thread,
    // and getDriver() returns null there because DriverManager keeps one driver per thread
    @Test
    public void validateAlerts(){
        System.out.println("Alerts test started ");
        alertsFramesWindowPage = new AlertsFramesWindowPage(getDriver());
        alertsFramesWindowPage.selectAlertsFrameWindow();
        alertsFramesWindowPage.clickOnAlerts();
        Assert.assertEquals(alertsFramesWindowPage.getAlertsHeading(), "Alerts");
        alertsFramesWindowPage.validateNormalAlertButton();
        Assert.assertEquals(alertsFramesWindowPage.acceptConfirmAlert(), "You selected Ok");
        Assert.assertEquals(alertsFramesWindowPage.dismissConfirmAlert(), "You selected Cancel");
        Assert.assertEquals(alertsFramesWindowPage.enterNameInPromptAlert("Sachin"), "You entered Sachin");
    }

    @Test
    public void validatedNestedFrames(){
        System.out.println("Frame test started ");
        alertsFramesWindowPage = new AlertsFramesWindowPage(getDriver());
        alertsFramesWindowPage.selectAlertsFrameWindow();
        alertsFramesWindowPage.clickOnNestedFrames();
        Assert.assertEquals(alertsFramesWindowPage.getNestedFramesHeading(), "Nested Frames");
        Assert.assertTrue(alertsFramesWindowPage.getNestedFramesDescription().startsWith("Sample Nested Iframe page."));
        Assert.assertEquals(alertsFramesWindowPage.getParentFrameText(), "Parent frame");
        Assert.assertEquals(alertsFramesWindowPage.getChildFrameText(), "Child Iframe");
    }

    // TO DO Browser Windows

    // TO DOModal Dialogue


   @AfterClass(alwaysRun = true)
    public void clean()
   {
       tearDown();
   }
}
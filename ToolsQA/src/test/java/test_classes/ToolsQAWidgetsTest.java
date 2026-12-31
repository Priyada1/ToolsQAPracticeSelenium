package test_classes;

import org.example.base.BaseClass;
import org.example.page_object.ToolQALoginPage;
import org.example.page_object.WidgetsPage;
import org.example.utilities.ReadConfig;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ToolsQAWidgetsTest extends BaseClass {
    ReadConfig config;
    String userName;
    String password;
    ToolQALoginPage loginPage;
    WidgetsPage widgetsPage;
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

    @Test
    public void testWidgetPageDropDown() {

        System.out.println("widget test started");
        widgetsPage = new WidgetsPage(getDriver());
        widgetsPage.clickOnWidgetsSection();
        widgetsPage.clickOnSelectMenu();
        Assert.assertEquals(widgetsPage.getSelectMenuHeading(), "Select Menu");
        widgetsPage.clickOnSelectOptionsAndPickValueFromDropDown();
        widgetsPage.clickOnOldSelectMenuAndSelectValue("Indigo");
    }

    @Test
    public void testSlider(){

        System.out.println("slider test started");
        widgetsPage = new WidgetsPage(getDriver());
        widgetsPage.clickOnWidgetsSection();
        widgetsPage.clickOnSliderPage();
        Assert.assertEquals(widgetsPage.getSliderHeading(), "Slider");
        widgetsPage.moveSliderAndValidateSliderValue();
    }

    @Test
    public void datepickerWidgetTest() {
        System.out.println("date picker test started");
        
        // Step 1: Open https://demoqa.com/login URL (already done in @BeforeClass setup)
        // Step 2: Login to portal (already done in @BeforeClass setUp)
        
        // Step 3: Click on widgets
        widgetsPage = new WidgetsPage(getDriver());
        widgetsPage.clickOnWidgetsSection();
        
        // Step 4: Click on date picker
        widgetsPage.clickOnDatePickerPage();
        Assert.assertEquals(widgetsPage.getDatePickerHeading(), "Date Picker");
        
        // Step 5: Select today's date
        widgetsPage.selectTodaysDate();
        
        System.out.println("date picker test completed");
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        tearDown();
    }








}
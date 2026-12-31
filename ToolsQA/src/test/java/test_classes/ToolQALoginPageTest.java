package test_classes;

import org.example.base.BaseClass;
import org.example.page_object.BookStorePage;
import org.example.page_object.ToolQALoginPage;
import org.example.page_object.ToolsQAProfilePage;
import org.example.utilities.ReadConfig;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ToolQALoginPageTest extends BaseClass {

String userName;
String password;
ToolQALoginPage loginPage;
ToolsQAProfilePage profilePage;
BookStorePage bookStorePage;
    @BeforeClass
    public void setUPClass() {
        ReadConfig readConfig = new ReadConfig();
        userName = readConfig.getUserName();
        password = readConfig.getPassword();
        setup();
       // driver.get(readConfig.getBaseUrl());
    }

    @Test
    public void loginTest() {
        loginPage = new ToolQALoginPage(getDriver());
        Assert.assertEquals(loginPage.getLoginHeading(), "Login");
        Assert.assertEquals(loginPage.getWelcomeText(), "Welcome,");
        Assert.assertEquals(loginPage.getLoginSubHeading(), "Login in Book Store");
        loginPage.enterUsername(userName);
        loginPage.enterPassword(password);
        loginPage.clickLoginBtn();
        loginPage.waitUntilLoggedIn();

        profilePage = new ToolsQAProfilePage(getDriver());
        Assert.assertEquals(profilePage.getLoggedInUserName(), userName);
        Assert.assertTrue(profilePage.isUserNameLabelDisplayed(), "User name label is not displayed");
        Assert.assertTrue(profilePage.isProfileMenuDisplayed(), "Profile menu is not displayed");
        profilePage.clickOnBookStore();

        bookStorePage = new BookStorePage(getDriver());
        Assert.assertEquals(bookStorePage.getBookStoreMenuText(), "Book Store");
       // bookStorePage.clickBookStore();
        bookStorePage.searchBookInsideBookStore("JavaScript");
        bookStorePage.validateBrokenLinkForBook();

        //div[@class='header-text' and text()='Elements']

    }




    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        tearDown();
    }
}
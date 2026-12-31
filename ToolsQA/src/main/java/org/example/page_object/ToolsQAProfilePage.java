package org.example.page_object;

import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ToolsQAProfilePage {

    WebDriver driver;
    private WebDriverWait wait;
    public ToolsQAProfilePage(WebDriver driver){
        this.driver =driver;
        PageFactory.initElements(driver,this);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
     //   super(driver);
    }

    @FindBy(xpath = "//span[@class='text' and text()='Profile']")
    private WebElement profile;

    @FindBy(xpath = "//label[contains(text(),'User Name : ')]")
    private WebElement userNameText;

    @FindBy(id = "userName-value")
    private WebElement userNameValue;

    @FindBy(id = "searchBox")
    private WebElement searchBox;

    @FindBy(id = "gotoStore")
    private WebElement goToBookStoreButton;

    @FindBy(xpath = "//span[@class='text' and text()='Book Store']")
    private WebElement bookStore;

    @FindBy(linkText = "")
    private WebElement test;


    public boolean isProfileMenuDisplayed() {
        return profile.isDisplayed();
    }

    public boolean isUserNameLabelDisplayed() {
        return userNameText.isDisplayed();
    }

    // The user name appears only after login is complete, so this also waits for the profile page
    public String getLoggedInUserName() {
        return wait.until(ExpectedConditions.visibilityOf(userNameValue)).getText();
    }

    public void clickOnBookStore(){
        wait.until(ExpectedConditions.elementToBeClickable(this.bookStore));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", bookStore);
        try {
            bookStore.click();
        } catch (ElementClickInterceptedException e) {
            // The advertisement at the bottom of the page can cover the menu
            js.executeScript("arguments[0].click();", bookStore);
        }
    }


}
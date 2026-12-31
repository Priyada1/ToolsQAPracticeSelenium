package org.example.page_object;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ElementsPage {
    private WebDriver driver;
    private WebDriverWait explicitWait;

    public ElementsPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        explicitWait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }


    @FindBy(xpath = "//div[@class='header-text' and text()='Elements']")
    private WebElement elements;

    @FindBy(xpath = "//span[@class='text' and text() ='Text Box']")
    private WebElement textBox;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Text Box']")
    private WebElement headingTextBox;

    @FindBy(id = "userName")
    private WebElement fullnameTextBox;

    @FindBy(xpath = "//input[@type='email']")   //input[@placeholder='name@example.com']
    private WebElement emailTextBox;

    @FindBy(id = "currentAddress")
    private WebElement currentAddressTextBox;

    @FindBy(xpath = "//textarea[@id='permanentAddress']")
    private WebElement permanentAdd;

    @FindBy(xpath = "//button[@id='submit' and @type ='button' and text()='Submit']")
    private WebElement submitButton;

    // checkBox webelement

    @FindBy(xpath = "//span[@class='text' and text()='Check Box']")
    private WebElement checkBoxPage;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Check Box']")
    private WebElement checkBoxHeading;

    @FindBy(id = "result")
    private WebElement checkBoxResult;

    // Radio bUtton
    @FindBy(xpath = "//span[@class='text' and text()='Radio Button']")
    private WebElement radioButtonPage;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Radio Button']")
    private WebElement radioButtonHeading;

    @FindBy(xpath = "//label[text()='Impressive']")
    private WebElement selectRadioButton;

    @FindBy(xpath = "//span[@class='text-success']")
    private WebElement selectedRadioButtonValue;

    //Element method
    public void clickOnElements() {
        // Clicking an open menu closes it, so click only when it is closed
        if (!textBox.isDisplayed()) {
            elements.click();
        }
        explicitWait.until(ExpectedConditions.visibilityOf(textBox));
    }

    public void clickOnTextBox() {
        textBox.click();
    }

    public String getTextBoxHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(headingTextBox)).getText().trim();
    }

    public void enterFullName(String fullName) {
        fullnameTextBox.sendKeys(fullName);
    }

    public void enterEmail(String email) {
        System.out.println("email class :  " + emailTextBox.getClass() + " tagname  " + emailTextBox.getTagName());
        emailTextBox.sendKeys(email);
    }

    public void enterCurrentAddress(String address) {
        currentAddressTextBox.sendKeys(address);
    }

    public void enterPermanentAddress(String permanentAddress) {
        permanentAdd.sendKeys(permanentAddress);
    }

    public void clickOnSubmitButton() {
        System.out.println("Submit button -text: " + submitButton.getText());
        JavascriptExecutor je = (JavascriptExecutor) driver;
        je.executeScript("arguments[0].click();", submitButton);
        // submitButton.click();
    }

    // CheckBox Methods

    public void clickOnCheckBoxPage() {
        checkBoxPage.click();
    }

    public String getCheckBoxHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(checkBoxHeading)).getText().trim();
    }

    // Opens the folders on the way (e.g. "Home", "Documents") and then selects the check box
    public void selectCheckBox(String name, String... parentFolders) {
        for (String folder : parentFolders) {
            driver.findElement(By.xpath("//span[@class='rc-tree-title' and text()='" + folder + "']"
                    + "/ancestor::div[@role='treeitem']/span[contains(@class,'rc-tree-switcher')]")).click();
        }
        WebElement checkBox = explicitWait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@role='checkbox' and @aria-label='Select " + name + "']")));
        checkBox.click();
    }

    public String getCheckBoxResult() {
        return explicitWait.until(ExpectedConditions.visibilityOf(checkBoxResult)).getText();
    }

    // Radio Buttton Methods
    public void clickOnRadioButtonPage() {
        radioButtonPage.click();
    }

    public String getRadioButtonHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(radioButtonHeading)).getText().trim();
    }

    public void selectRadioButton(String input) {
        WebElement element = driver.findElement(By.xpath("//label[text()='" + input + "']"));
        explicitWait.until(ExpectedConditions.elementToBeClickable(element));
        element.click();
    }

    public String getSelectedRadioButtonValue() {
        return explicitWait.until(ExpectedConditions.visibilityOf(selectedRadioButtonValue)).getText().trim();
    }

    // Web Table

    @FindBy(xpath = "//span[@class='text' and text()='Web Tables']")
    private WebElement webTablePage;

    @FindBy(id = "addNewRecordButton")
    private WebElement addButton;

    @FindBy(id = "firstName")
    private WebElement firstName;

    @FindBy(id = "lastName")
    private WebElement lastName;

    @FindBy(id = "userEmail")
    private WebElement email;

    @FindBy(xpath = "//input[@id='age']")
    private WebElement age;

    @FindBy(xpath = "//input[@id='salary']")
    private WebElement salary;

    @FindBy(xpath = "//input[@id='department']")
    private WebElement department;

    @FindBy(id ="submit")
    private WebElement submit;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Web Tables']")
    private WebElement webTableHeading;

    public void clickOnWebTablePage() {
        webTablePage.click();
    }

    public String getWebTableHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(webTableHeading)).getText().trim();
    }

    public void addValuesToWebTable(List<String> input){

        addButton.click();
        firstName.sendKeys(input.get(0));
        lastName.sendKeys(input.get(1));
        email.sendKeys(input.get(2));
        age.sendKeys(input.get(3));
        salary.sendKeys(input.get(4));
        department.sendKeys(input.get(5));
        submit.click();
        System.out.println("List value added inside Web Table");
    }

    // Column order in the table: First Name, Last Name, Age, Email, Salary, Department
    public List<String> getWebTableRow(String firstNameInRow) {
        WebElement row = explicitWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//tbody/tr[td[1][text()='" + firstNameInRow + "']]")));
        List<String> values = new ArrayList<>();
        /*
        "./td" starts with a dot, so it searches only inside this row and not in the whole page.
         */
        for (WebElement cell : row.findElements(By.xpath("./td"))) {
            values.add(cell.getText().trim());
        }
        return values;
    }

    //Button Page

    @FindBy(xpath = "//span[@class='text' and text()='Buttons']")
    private WebElement buttonPage;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Buttons']")
    private WebElement buttonPageHeading;

    @FindBy(id ="doubleClickBtn")
    private WebElement doubleClickButton;

    @FindBy(id ="rightClickBtn")
    private WebElement rightClickBtn;

    @FindBy(xpath ="//button[text()='Click Me']")
    private WebElement ClickMeBtn;


    @FindBy(id ="doubleClickMessage")
    private WebElement doubleClickMessage;

    @FindBy(id ="rightClickMessage")
    private WebElement rightClickMessage;

    @FindBy(id ="dynamicClickMessage")
    private WebElement dynamicClickMessage;


    public void clickOnButtonPage() {
        explicitWait.until(ExpectedConditions.elementToBeClickable(buttonPage));
        buttonPage.click();
    }

    public String getButtonPageHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(buttonPageHeading)).getText().trim();
    }

    public String doubleClickAndGetMessage() {
        new Actions(driver).doubleClick(doubleClickButton).perform();
        return explicitWait.until(ExpectedConditions.visibilityOf(doubleClickMessage)).getText().trim();
    }

    public String rightClickAndGetMessage() {
        new Actions(driver).contextClick(rightClickBtn).perform();
        return explicitWait.until(ExpectedConditions.visibilityOf(rightClickMessage)).getText().trim();
    }

    public String clickAndGetMessage() {
        ClickMeBtn.click();
        return explicitWait.until(ExpectedConditions.visibilityOf(dynamicClickMessage)).getText().trim();
    }

    //Link Page

    @FindBy(xpath = "//span[@class='text' and text()='Links']")
    private WebElement linkPage;

    @FindBy(xpath = "//h1[@class='text-center' and text() ='Links']")
    private WebElement linkPageHeading;

    @FindBy(xpath = "//div[@id ='linkWrapper']/p/a")
    private WebElement allLinks;

    @FindBy(xpath = "//div[@id ='linkWrapper']/p/a[@id='simpleLink']")
    private WebElement simpleLink;

    @FindBy(xpath = "//div[@id ='linkWrapper']/p/a[@id='dynamicLink']")
    private  WebElement dynamicLink;

    @FindBy(xpath ="//p[@id ='linkResponse']")
    private WebElement linkResponse;

    public void clickOnLinksPage() {
        linkPage.click();
    }

    public String getLinksHeading() {
        return explicitWait.until(ExpectedConditions.visibilityOf(linkPageHeading)).getText().trim();
    }

    // Clicks every link that calls an API and returns the message shown for each one
    public List<String> clickApiLinksAndGetResponses() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");

        List<String> responses = new ArrayList<>();
        By responseLocator = By.id("linkResponse");
        String previousResponse = "";
        for (WebElement link : driver.findElements(By.xpath("//div[@id ='linkWrapper']/p/a"))) {
            String href = link.getDomAttribute("href");
            // Home links open a new tab and do not show a response
            if (href.equals(simpleLink.getDomAttribute("href")) || href.equals(dynamicLink.getDomAttribute("href"))) {
                continue;
            }
            link.click();
            // Wait for the new message, not the one from the previous link
            String oldText = previousResponse;
            explicitWait.until(d -> !d.findElement(responseLocator).getText().equals(oldText));
            previousResponse = driver.findElement(responseLocator).getText();
            responses.add(previousResponse);
        }
        return responses;
    }

    public List<String> findAllLinks(){
       List<String> links = new ArrayList<>();
        List<WebElement> linkElement = driver.findElements(By.xpath("//div[@id ='linkWrapper']/p/a"));
        if(!linkElement.isEmpty()){
            for(WebElement l :linkElement){
                links.add(l.getDomAttribute("href"));
                System.out.println(">>>>>>"+l.getDomAttribute("href"));
            }
        }
        return links;
    }

    public String findSimpleLink(){
        return simpleLink.getDomAttribute("href");
       // return simpleLinkUrl;
    }

    public String findDynamicLink(){
        return dynamicLink.getDomAttribute("href");
    }

    // Opens the Home link in a new tab, reads its URL, closes it and comes back
    public String openSimpleLinkAndGetUrl() {
        String originalWindow = driver.getWindowHandle();
        simpleLink.click();
        explicitWait.until(ExpectedConditions.numberOfWindowsToBe(2));

        for (String window : driver.getWindowHandles()) {
            if (!window.equals(originalWindow)) {
                driver.switchTo().window(window);
                break;
            }
        }
        explicitWait.until(ExpectedConditions.not(ExpectedConditions.urlToBe("about:blank")));
        String url = driver.getCurrentUrl();
        driver.close();
        driver.switchTo().window(originalWindow);
        return url;
    }
}

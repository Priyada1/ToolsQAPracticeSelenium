import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class SeleniumDemoQATest {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup(){

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.get("https://demoqa.com/automation-practice-form");
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(10000));
        wait = new WebDriverWait(driver,Duration.ofMillis(10000));
    }

    @Test
    public void fillFormTest(){
        String gender_input="3";
        WebElement firstName = driver.findElement(By.id("firstName"));
        firstName.sendKeys("TESTQA");
        driver.findElement(By.id("lastName")).sendKeys("Manager");
        driver.findElement(By.xpath("//input[@placeholder='name@example.com']")).sendKeys("TestQA@gmail.com");
        driver.findElement(By.id("gender-radio-"+gender_input)).click();
        driver.findElement(By.cssSelector("#userNumber")).sendKeys("9876543211");
        driver.findElement(By.cssSelector("#dateOfBirthInput")).click();

        WebElement selectMonth = driver.findElement(By.className("react-datepicker__month-select"));
        Select select = new Select(selectMonth);
        select.selectByValue("4");

        WebElement selectYear = driver.findElement(By.className("react-datepicker__year-select"));
        Select select1 = new Select(selectYear);
        select1.selectByValue("1994");


        // The day's aria-label looks like "Choose Thursday, May 5th, 1994" (note the comma after "5th").
        String targetLabel = "May 5th, 1994";
        String xpath = String.format("//div[contains(@class,'react-datepicker__day') and contains(@aria-label, '%s')]", targetLabel);
        WebElement day = driver.findElement(By.xpath(xpath));
        day.click();

        // The input should now show the selected date.
        String selectedDate = driver.findElement(By.id("dateOfBirthInput")).getDomProperty("value");
        Assert.assertEquals(selectedDate, "05 May 1994");

        String value = "2";

// 1. Subjects (React Select on DemoQA usually needs the inner input + Enter/autocomplete click)
        WebElement subjectInput = driver.findElement(
                By.xpath("//div[@id='subjectsContainer']//input")
        );
        // Pressing Enter before the suggestion list appears SUBMITS THE FORM (the "Thanks for submitting" modal
        // then covers the page). So type, wait until the suggestion is shown, and only then press Enter.
        By firstSuggestion = By.cssSelector("[class*='auto-complete__option']");
        for (String subject : new String[]{"Maths", "English"}) {
            subjectInput.sendKeys(subject);
            wait.until(ExpectedConditions.visibilityOfElementLocated(firstSuggestion));
            subjectInput.sendKeys(Keys.ENTER);
        }

        // Each chosen subject is shown as a chip; check both were added.
        By chips = By.cssSelector("[class*='auto-complete__multi-value__label']");
        List<String> chosen = driver.findElements(chips).stream().map(WebElement::getText).toList();
        Assert.assertEquals(chosen, List.of("Maths", "English"));

// 2. Checkbox (use a <label> if a native <input> is covered/intercepted)
        // Scroll the hobby into the middle of the screen and click its <label>, which ticks the same checkbox.
        WebElement hobbyCheckbox = driver.findElement(By.id("hobbies-checkbox-" + value));
        WebElement hobbyLabel = driver.findElement(By.cssSelector("label[for='hobbies-checkbox-" + value + "']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", hobbyLabel);
        wait.until(ExpectedConditions.elementToBeClickable(hobbyLabel)).click();
        Assert.assertTrue(hobbyCheckbox.isSelected(), "Hobby checkbox " + value + " should be selected");




    }

    @AfterClass
    public void tearDown(){
        if (driver != null) {
            driver.quit();
        }
    }
}

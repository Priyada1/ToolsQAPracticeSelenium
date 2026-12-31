package practice_test;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.sql.DriverManager;
import java.time.Duration;

public class DemoQATest {

    WebDriver driver;
    WebDriverWait wait;


    @BeforeClass
    public void setDriver()
    {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.get("https://demoqa.com/auto-complete");
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(10000));
        wait = new WebDriverWait(driver,Duration.ofMillis(10000));
    }

    @Test
    public void hiddenElementTest(){

        System.out.println("test started");

//        By typeMutiColour = By.xpath("//div[@id='react-select-2-placeholder']/parent::div/div[2]");
//        wait.until(ExpectedConditions.elementToBeClickable(typeMutiColour)).click();
        driver.findElement(By.id("autoCompleteMultipleInput")).sendKeys("re");


        WebElement element = driver.findElement(By.xpath("//div[@role='listbox']/div[text()='Green']"));
        element.click();

        WebElement greenSelected= driver.findElement(By.xpath("//div[contains(@class,'multi-value__label') and text()='Green']"));
        Assert.assertEquals(greenSelected.getText(),"Green");

        driver.findElement(By.id("autoCompleteMultipleInput")).sendKeys("blu");
        WebElement blue_element = driver.findElement(By.xpath("//div[@role='listbox']/div[text()='Blue']"));
        blue_element.click();

        WebElement blueSelected= driver.findElement(By.xpath("//div[contains(@class,'multi-value__label') and text()='Blue']"));
        Assert.assertEquals(blueSelected.getText(),"Blue");







    }

}

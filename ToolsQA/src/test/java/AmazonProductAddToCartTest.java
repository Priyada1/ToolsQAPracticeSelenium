import org.example.base.AmazonBaseClass;
import org.example.base.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AmazonProductAddToCartTest extends AmazonBaseClass {

    @BeforeClass
    public void setUp(){
        setup();
    }

    @Test
    public void addToCartTest() throws InterruptedException {
        System.out.println("started :::     ");
        WebDriver driver = getDriver();
        WebDriverWait wait = getWait();

        WebElement searchBox = driver.findElement(By.id("twotabsearchtextbox"));
        searchBox.sendKeys("samsung s24 ultra 5g mobile");
        WebElement searchButton = driver.findElement(By.id("nav-search-submit-button"));
        searchButton.click();

        JavascriptExecutor je = (JavascriptExecutor) driver;

        // Wait for the first result's "Add to cart" button instead of a fixed sleep
        // (Amazon's a-autoid-N ids change on every search, so they are not reliable)
        By addToCartBtn = By.xpath("(//button[@name='submit.addToCart'] | //input[@name='submit.addToCart'])[1]");
        WebElement addtoCart = wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn));
        je.executeScript("arguments[0].scrollIntoView({block:'center'});", addtoCart);
        try {
            addtoCart.click();
        } catch (ElementClickInterceptedException e) {
            // Something (popup / sticky header) covers the button: click it via JavaScript
            je.executeScript("arguments[0].click();", addtoCart);
        }

        // Wait until the cart count updates before opening the cart
        wait.until(ExpectedConditions.not(
                ExpectedConditions.textToBe(By.id("nav-cart-count"), "0")));

        WebElement cart = wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-cart-count-container")));
        cart.click();

        //validate cart has samsung s24 ultra 5g mobile
       // WebElement cartItem = driver.findElement(By.xpath("//span[text()='Samsung']"));
        WebElement item1 = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(//li[@class='sc-item-product-title-cont'])[1]")));
        Assert.assertTrue(item1.getText().contains("Samsung"));

    }


}
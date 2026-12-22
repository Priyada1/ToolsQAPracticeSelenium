package SpecificTestcases;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * iframe practice on https://demoqa.com/frames
 *
 * The page looks like this:
 *
 *   <h1>Frames</h1>                                  <- main page
 *   <iframe id="frame1" src="/sample"> ... </iframe> <- a separate page inside the page
 *       <h1 id="sampleHeading">This is a sample page</h1>
 *   <iframe id="frame2" src="/sample"> ... </iframe> <- a second, smaller copy
 *       <h1 id="sampleHeading">This is a sample page</h1>
 *
 * The driver can only look at ONE page at a time: the main page OR one frame.
 * switchTo().frame(...) moves it into a frame; switchTo().defaultContent() moves it back.
 *
 * ===================================== THEORY =====================================
 * What is an iframe?
 *   An <iframe> (inline frame) shows a separate HTML page inside the current page.
 *   It has its own document, so the main page's locators cannot see inside it.
 *   Used for: ads, YouTube/Maps embeds, payment forms, rich text editors.
 *
 * Symptom:
 *   NoSuchElementException although the element is visible on screen.
 *   In DevTools, one of its parents is an <iframe>.
 *
 * Ways to switch INTO a frame:
 *   driver.switchTo().frame(0);                 // by index (0 = first frame) - breaks if order changes
 *   driver.switchTo().frame("frame1");          // by name or id - tries NAME first (slow with implicit wait)
 *   driver.switchTo().frame(iframeElement);     // by WebElement - works for any frame you can locate
 *   wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("frame1"))); // best: waits + switches
 *
 * Ways to switch OUT:
 *   driver.switchTo().parentFrame();            // one level up (for nested frames)
 *   driver.switchTo().defaultContent();         // straight back to the main page
 *
 * Rules to remember:
 *   - Only one context at a time: inside a frame you cannot find main page elements, and the other way round.
 *   - To go from frame1 to frame2 (side by side), go back out first: defaultContent() -> frame2.
 *   - Nested frames: switch in level by level (outer, then inner); parentFrame() goes back one level.
 *   - Inside a frame, every locator type works (id, CSS, XPath ...).
 *   - Switching to a frame that is not loaded yet throws NoSuchFrameException -> use the explicit wait.
 * ==================================================================================
 */
public class IFrameTest {

    private static final String URL = "https://demoqa.com/frames";
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Each test starts from a freshly loaded page, with the driver on the main page.
    @BeforeMethod
    public void openPage() {
        driver.get(URL);
    }

    @Test
    public void normalLocatorCannotSeeInsideIframe() {
        // Wait until frame1 is on the page.
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("frame1")));

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);// 1. turn off
        // Setting it to ZERO means "check once, and if it's not there, say so right away": no need to wait for 10 sec
        try {
            // #sampleHeading is inside the iframe, so it is not part of the main page's HTML.
            List<WebElement> found = driver.findElements(By.id("sampleHeading")); // 2. answers instantly
            Assert.assertTrue(found.isEmpty(), "Normal locator should NOT find elements inside an iframe");
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));// 3. turn back on
        }
    }

    @Test
    public void switchToFrameById() {
        // Waits for the frame to be ready AND switches into it, in one step.
        // Use By.id, not the plain string "frame1": with a string, Selenium first looks for a frame
        // with that NAME, waits the whole 10 s implicit wait, and only then tries the id.
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("frame1")));

        // Now the driver is inside frame1: XPath, CSS, id... all work as usual.
        WebElement heading = driver.findElement(By.id("sampleHeading"));
        System.out.println("frame1 heading: " + heading.getText());
        Assert.assertEquals(heading.getText(), "This is a sample page");

        // Go back to the main page. Without this, the main page's elements can't be found.
        driver.switchTo().defaultContent();
        WebElement mainHeading = driver.findElement(By.xpath("//h1[text()='Frames']"));
        Assert.assertEquals(mainHeading.getText(), "Frames");
    }

    @Test
    public void switchToFrameByWebElement() {
        // Use this when the frame has no id/name: find the <iframe> like any element.
        WebElement frame2 = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("iframe#frame2")));

        // Pass the <iframe> element itself.
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frame2));

        WebElement heading = driver.findElement(By.id("sampleHeading"));
        System.out.println("frame2 heading: " + heading.getText());
        Assert.assertEquals(heading.getText(), "This is a sample page");

        driver.switchTo().defaultContent();
    }

    @Test
    public void switchBetweenTwoFrames() {
        // Into frame1 ...
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("frame1")));
        String frame1Text = driver.findElement(By.id("sampleHeading")).getText();

        // ... you CANNOT switch from frame1 straight into frame2: frame2 is on the main page,
        // not inside frame1. Go back to the main page first.
        driver.switchTo().defaultContent();

        // ... then into frame2.
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("frame2")));
        String frame2Text = driver.findElement(By.id("sampleHeading")).getText();

        Assert.assertEquals(frame1Text, frame2Text, "Both frames load the same sample page");
        driver.switchTo().defaultContent();
    }

    // Safety net: if a test fails inside a frame, the next test still starts on the main page.
    @AfterMethod
    public void backToMainPage() {
        driver.switchTo().defaultContent();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

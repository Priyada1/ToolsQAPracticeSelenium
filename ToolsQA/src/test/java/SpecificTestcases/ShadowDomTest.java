package SpecificTestcases;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Shadow DOM practice on http://watir.com/examples/shadow_dom.html
 *
 * The page looks like this:
 *
 *   <div id="shadow_host">                        <- shadow host (normal element)
 *     #shadow-root (open)
 *       <span id="shadow_content"><span class="info">some text</span></span>
 *       <div id="nested_shadow_host">             <- shadow host INSIDE the shadow DOM
 *         #shadow-root (open)
 *           <div id="nested_shadow_content"><div>nested text</div></div>
 *       </div>
 *       <input type="text" />
 *       <input type="checkbox" />
 *   </div>
 *
 * ===================================== THEORY =====================================
 * What is a shadow DOM?
 *   A hidden, separate piece of HTML attached to one element. Its HTML and CSS are kept
 *   apart from the rest of the page, so styles and ids cannot clash.
 *   Used for: web components (custom tags like <my-login-form>), and by the browser itself
 *   (inside <input type="date">, <video> controls).
 *
 * Terms:
 *   Shadow host  - the normal element the shadow DOM is attached to (here: div#shadow_host)
 *   Shadow root  - where the hidden HTML starts; shown as "#shadow-root" in DevTools
 *   open/closed  - open: JavaScript and Selenium can get in; closed: they cannot
 *
 * Symptom:
 *   NoSuchElementException although the element is visible on screen.
 *   In DevTools, one of its parents shows "#shadow-root".
 *
 * How to get in (Selenium 4):
 *   WebElement host        = driver.findElement(By.id("shadow_host"));     // 1. normal locator
 *   SearchContext root     = host.getShadowRoot();                         // 2. get the shadow root
 *   WebElement element     = root.findElement(By.cssSelector("#content")); // 3. search inside it
 *
 * Older way (JavaScript):
 *   js.executeScript("return document.querySelector('#shadow_host').shadowRoot.querySelector('#content')");
 *
 * Rules to remember:
 *   - Inside a shadow root use CSS selectors only - XPath does not work there.
 *   - Nested shadow DOM: call getShadowRoot() again on the inner host, level by level.
 *   - No switching needed: unlike an iframe, there is no "switch back".
 *   - Closed shadow roots cannot be opened with getShadowRoot().
 *
 * iframe vs shadow DOM:
 *                       iframe                          shadow DOM
 *   What it is          a whole page inside the page    hidden HTML inside one element
 *   How to get in       driver.switchTo().frame(...)    host.getShadowRoot()
 *   Switch back?        yes, defaultContent()           no
 *   XPath inside?       yes                             no, CSS only
 * ==================================================================================
 */
public class ShadowDomTest {

    private static final String URL = "http://watir.com/examples/shadow_dom.html";
    private WebDriver driver;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        // This practice page is only served over http. Chrome tries https:// first ("HTTPS upgrade"),
        // which sometimes leaves the browser on an error page instead of the real one. Turn that off.
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-features=HttpsUpgrades");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    // Each test starts from a freshly loaded page.
    @BeforeMethod
    public void openPage() {
        driver.get(URL);
    }

    @Test
    public void normalLocatorCannotSeeInsideShadowDom() {
        // Turn off the implicit wait, otherwise findElements() waits 10 s before returning "nothing found".
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            // #shadow_content is visible on screen, but it is inside the shadow DOM,
            // so a search from the driver (the main page) does not find it.
            List<WebElement> found = driver.findElements(By.cssSelector("#shadow_content"));
            Assert.assertTrue(found.isEmpty(), "Normal locator should NOT find elements inside a shadow root");
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }

    @Test
    public void readTextInsideShadowDom() {
        // 1. Find the shadow host with a normal locator (it is on the main page).
        WebElement shadowHost = driver.findElement(By.id("shadow_host"));

        // 2. Get its shadow root. A SearchContext is "something you can call findElement on".
        SearchContext shadowRoot = shadowHost.getShadowRoot();

        // 3. Search INSIDE the shadow root. Only CSS selectors work here (no XPath).
        WebElement content = shadowRoot.findElement(By.cssSelector("#shadow_content"));

        System.out.println("Shadow text: " + content.getText());
        Assert.assertEquals(content.getText(), "some text");
    }

    @Test
    public void typeAndClickInsideShadowDom() {
        SearchContext shadowRoot = driver.findElement(By.id("shadow_host")).getShadowRoot();

        // Elements found in the shadow root work like any other element: sendKeys, click, ...
        WebElement textBox = shadowRoot.findElement(By.cssSelector("input[type='text']"));
        textBox.sendKeys("Hello Shadow DOM");
        Assert.assertEquals(textBox.getDomProperty("value"), "Hello Shadow DOM");

        WebElement checkbox = shadowRoot.findElement(By.cssSelector("input[type='checkbox']"));
        checkbox.click();
        Assert.assertTrue(checkbox.isSelected(), "Checkbox inside shadow DOM should be checked");
    }

    @Test
    public void readTextInsideNestedShadowDom() {
        // Outer shadow root: host is on the main page.
        SearchContext outerShadowRoot = driver.findElement(By.id("shadow_host")).getShadowRoot();

        // Inner shadow root: its host is INSIDE the outer shadow root, so find it from there.
        SearchContext innerShadowRoot = outerShadowRoot
                .findElement(By.cssSelector("#nested_shadow_host"))
                .getShadowRoot();

        // Now search inside the inner shadow root.
        WebElement nestedContent = innerShadowRoot.findElement(By.cssSelector("#nested_shadow_content"));

        System.out.println("Nested shadow text: " + nestedContent.getText());
        Assert.assertEquals(nestedContent.getText(), "nested text");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

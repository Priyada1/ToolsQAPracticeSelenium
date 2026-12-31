package SpecificTestcases;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Calendar practice on https://www.redbus.in/
 * Search buses from Delhi to Patna on a date 3 months from today.
 *
 * Locator tip for this site:
 *   redbus class names have a generated hash, e.g. "dateInputWrapper___74d4df".
 *   The hash changes every time redbus rebuilds the site, so locators using it break.
 *   Use ids, aria-labels, roles, or contains(@class,'dateInputWrapper') instead.
 */
public class CalendarTest {
//setTimeout(() => { debugger; }, 10000)
    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.redbus.in/");
    }

    @Test
    public void redbusDateSelection() {
        System.out.println("test started");

        // Date to book: 3 months from today. Calculated at runtime, so the test never picks a past date.
        LocalDate journeyDate = LocalDate.now().plusMonths(3);

        selectCity("srcinput", "Delhi");
        selectCity("destinput", "Patna");
        selectDate(journeyDate);

        // Search button: found by its aria-label, not by its hashed class.
        driver.findElement(By.cssSelector("button[aria-label='Search buses']")).click();

        // The results page URL contains the route, e.g. /bus-tickets/delhi-to-patna?...
        wait.until(ExpectedConditions.urlContains("bus-tickets"));
        String url = driver.getCurrentUrl();
        System.out.println("Results URL: " + url);
        Assert.assertTrue(url.toLowerCase().contains("delhi-to-patna"), "Results page should be for Delhi to Patna");

        // The URL also carries the journey date, e.g. onward=23-Mar-2027. Check it is the date we picked.
        String urlDate = journeyDate.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH));
        Assert.assertTrue(url.contains("onward=" + urlDate), "Results page should be for " + urlDate);
    }

    /**
     * Types a city into the From / To box and picks the first matching suggestion.
     *
     * @param inputId "srcinput" (From) or "destinput" (To)
     * @param city    e.g. "Delhi"
     */
    private void selectCity(String inputId, String city) {
        // A <div> wrapper lies on top of the <input>, so clicking the input itself throws
        // ElementClickInterceptedException. Click the wrapper instead; it puts the cursor in the input.
        By wrapper = By.xpath("//input[@id='" + inputId + "']/ancestor::div[contains(@class,'srcDestWrapper')]");
        wait.until(ExpectedConditions.elementToBeClickable(wrapper)).click();

        driver.findElement(By.id(inputId)).sendKeys(city);

        // Suggestions: each has class "suggestion-item" and its name in a role="heading" element,
        // e.g. "Delhi (All Locations)". Wait for the first one that starts with the city name.
        By firstMatch = By.xpath("(//*[contains(@class,'suggestion-item')]"
                + "[.//*[@role='heading' and starts-with(normalize-space(), '" + city + "')]])[1]");
        wait.until(ExpectedConditions.elementToBeClickable(firstMatch)).click();
    }

    /**
     * Opens the calendar, moves forward month by month until the date is shown, and clicks it.
     */
    private void selectDate(LocalDate date) {
        // Open the calendar.
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[aria-label='Select date of journey']"))).click();

        // Every date in the calendar has an aria-label like "Monday, March 23, 2027".
        // Build that label for our date. Locale.ENGLISH so day/month names are in English on any PC.
        String label = date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH));
        By dateCell = By.cssSelector("[role='button'][aria-label='" + label + "']");

        // The "next month" arrow's aria-label is e.g. "Next month, January 2027".
        By nextMonthArrow = By.cssSelector("[role='button'][aria-label^='Next month']");

        // Wait until the calendar has opened (its "next month" arrow is visible).
        wait.until(ExpectedConditions.visibilityOfElementLocated(nextMonthArrow));

        // While the date is not in the visible month, click "next month" (at most 12 times).
        driver.manage().timeouts().implicitlyWait(Duration.ZERO); // findElements must answer instantly here
        try {
            for (int i = 0; i < 12 && driver.findElements(dateCell).isEmpty(); i++) {
                goToNextMonth(nextMonthArrow);
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        }

        // The date must exist AND be bookable. Past or blocked dates have data-datetype="DISABLED".
        WebElement cell = wait.until(ExpectedConditions.elementToBeClickable(dateCell));
        Assert.assertEquals(cell.getDomAttribute("data-datetype"), "AVAILABLE", label + " should be bookable");
        System.out.println("Selecting date: " + label);
        cell.click();

        // After a date is picked, the calendar closes.
        List<WebElement> openCalendar = driver.findElements(By.cssSelector("[aria-labelledby='home-search-calendar-dialog-title']"));
        wait.until(ExpectedConditions.invisibilityOfAllElements(openCalendar));
    }

    /**
     * Clicks the "next month" arrow and waits until the next month is shown.
     *
     * The arrow's label tells which month comes next, e.g. "Next month, January 2027".
     * When the month changes, that label changes too ("Next month, February 2027").
     *
     * The calendar slides in when it opens, so a click made while it is still moving can miss
     * the arrow (no error, just nothing happens). If the label has not changed after 3 s,
     * the click had no effect, so clicking again is safe: it cannot skip a month.
     */
    private void goToNextMonth(By nextMonthArrow) {
        String before = driver.findElement(nextMonthArrow).getDomAttribute("aria-label");

        // Short wait; it also ignores "stale" errors, because the calendar is re-drawn when the month changes.
        WebDriverWait monthWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        monthWait.ignoring(StaleElementReferenceException.class);

        for (int attempt = 1; attempt <= 3; attempt++) {
            wait.until(ExpectedConditions.elementToBeClickable(nextMonthArrow)).click();
            try {
                monthWait.until(d -> !before.equals(d.findElement(nextMonthArrow).getDomAttribute("aria-label")));
                return; // month changed -> done
            } catch (TimeoutException e) {
                System.out.println("Month did not change after click " + attempt + ", clicking again");
            }
        }
        Assert.fail("Calendar did not move past: " + before);
    }

    @AfterClass
    public void cleanUp() {
        if (driver != null) {
            driver.quit();
        }
    }
}

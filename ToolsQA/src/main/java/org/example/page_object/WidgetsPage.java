package org.example.page_object;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WidgetsPage {

    private WebDriver driver;
    private WebDriverWait explicitWait;

    public WidgetsPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        explicitWait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @FindBy(xpath = "//div[@class='header-text' and text()='Widgets']")
    private WebElement widgets;

    @FindBy(xpath = "//span[@class ='text' and text()='Select Menu']")
    private WebElement selectMenu;

    @FindBy(xpath = "//div[@id='selectMenuContainer']/h1[text()='Select Menu']")
    private WebElement selectMenuHeading;

    @FindBy(xpath = "//div[@id='withOptGroup']/div")
    private WebElement selectOptions;


    //
    @FindBy(id = "oldSelectMenu")
    public WebElement oldSelectMenu;

    public void clickOnWidgetsSection() {
        widgets.click();
    }

    public void clickOnSelectMenuAndValidatePage() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        By selectMenuLocator = By.xpath("//span[@class ='text' and text()='Select Menu']");
        
        // Wait for Widgets section to expand - wait for any menu item to be visible
        try {
            WebDriverWait waitForMenu = new WebDriverWait(driver, Duration.ofSeconds(15));
            // Wait for at least one menu item in Widgets section to be visible
            waitForMenu.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class,'element-list')]//span[@class='text']")));
        } catch (Exception e) {
            System.out.println("Warning: Menu items may not be fully loaded");
        }
        
        // Wait for the Select Menu element to be present in the DOM
        WebElement element = explicitWait.until(ExpectedConditions.presenceOfElementLocated(selectMenuLocator));
        
        // Scroll the element into view using JavaScript
        js.executeScript("arguments[0].scrollIntoView({behavior: 'auto', block: 'center', inline: 'center'});", element);
        
        // Wait a bit for scroll animation
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        
        // Try to wait for visibility, but if it fails, use JavaScript click
        try {
            WebDriverWait longerWait = new WebDriverWait(driver, Duration.ofSeconds(15));
            element = longerWait.until(ExpectedConditions.visibilityOfElementLocated(selectMenuLocator));
            // Element is visible, try normal click
            longerWait.until(ExpectedConditions.elementToBeClickable(element));
            try {
                element.click();
            } catch (Exception e) {
                // Fallback to JavaScript click
                js.executeScript("arguments[0].click();", element);
            }
        } catch (TimeoutException e) {
            // Element exists but not visible - use JavaScript click directly
            System.out.println("Element not visible after wait, using JavaScript click");
            element = driver.findElement(selectMenuLocator);
            js.executeScript("arguments[0].click();", element);
        }
        
        // Wait for the page to load and validate
        explicitWait.until(ExpectedConditions.visibilityOf(selectMenuHeading));
        Assert.assertTrue(selectMenuHeading.isDisplayed());
        Assert.assertEquals(selectMenuHeading.getText().trim(), "Select Menu");
    }

    public void clickOnSelectOptionsAndPickValueFromDropDown() {
        selectOptions.click();
        WebElement element = driver.findElement(By.xpath("//div[@class =' css-26l3qy-menu']/descendant::div[2]/child::div[2]/div[1]"));
        element.click();

    }

    public void clickOnOldSelectMenuAndSelectValue(String val) {

        Select select = new Select(oldSelectMenu);
        select.selectByVisibleText(val);

        List<WebElement> list= select.getOptions();
        for(WebElement option:list)
        {
            System.out.println(option.getText());
        }

    }

    //Slider

    @FindBy(xpath = "//span[@class = 'text' and text() ='Slider']")
    private WebElement slider;

    @FindBy(xpath = "//input[@type='range']")
    private WebElement sliderRange;

    @FindBy(id ="sliderValue")
    private WebElement sliderValue;

    @FindBy(xpath ="//h1[@class ='text-center' and text() = 'Slider']")
    private WebElement sliderHeading;


    public void clickOnSliderPageAndValidate(){

        slider.click();
        Assert.assertTrue(sliderHeading.isDisplayed());
        Assert.assertEquals(sliderHeading.getText().trim(),"Slider");

    }

    public void moveSliderAndValidateSliderValue(){

        Actions action = new Actions(driver);
        System.out.println("slider-location before : "+ sliderRange.getLocation()); //(455, 523)
//        System.out.println("slider-size: "+ sliderRange.getSize()); //(605, 38)
//        action.dragAndDropBy(sliderRange,50,363).perform();
//        System.out.println("slider-location: "+ sliderRange.getLocation());
        action.moveToElement(sliderRange)
                .clickAndHold()
                .moveByOffset(50, 0)  // Horizontal
                .release()
                .perform();
        System.out.println("slider-location after : "+ sliderRange.getLocation()); //(455, 363)
        System.out.println("slider- value: "+ sliderValue.getDomAttribute("value"));

        //2nd way

        JavascriptExecutor je = (JavascriptExecutor) driver;
        je.executeScript("arguments[0].setAttribute('value','97')",sliderValue);

        System.out.println("slider-location after : "+ sliderRange.getLocation()); //(455, 363)
        System.out.println("slider-value: "+ sliderValue.getDomAttribute("value"));







    }

    //Date Picker
    @FindBy(xpath = "//span[@class ='text' and text()='Date Picker']")
    private WebElement datePicker;

    @FindBy(xpath = "//h1[@class ='text-center' and text() = 'Date Picker']")
    private WebElement datePickerHeading;

    @FindBy(id = "datePickerMonthYearInput")
    private WebElement datePickerInput;

    public void clickOnDatePickerPageAndValidate() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        By datePickerLocator = By.xpath("//span[@class ='text' and text()='Date Picker']");
        
        // Wait for Widgets section to expand - wait for any menu item to be visible
        try {
            WebDriverWait waitForMenu = new WebDriverWait(driver, Duration.ofSeconds(15));
            waitForMenu.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class,'element-list')]//span[@class='text']")));
        } catch (Exception e) {
            System.out.println("Warning: Menu items may not be fully loaded");
        }
        
        // Wait for the Date Picker element to be present in the DOM
        WebElement element = explicitWait.until(ExpectedConditions.presenceOfElementLocated(datePickerLocator));
        
        // Scroll the element into view using JavaScript
        js.executeScript("arguments[0].scrollIntoView({behavior: 'auto', block: 'center', inline: 'center'});", element);
        
        // Wait a bit for scroll animation
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        
        // Try to wait for visibility, but if it fails, use JavaScript click
        try {
            WebDriverWait longerWait = new WebDriverWait(driver, Duration.ofSeconds(15));
            element = longerWait.until(ExpectedConditions.visibilityOfElementLocated(datePickerLocator));
            longerWait.until(ExpectedConditions.elementToBeClickable(element));
            try {
                element.click();
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", element);
            }
        } catch (TimeoutException e) {
            System.out.println("Element not visible after wait, using JavaScript click");
            element = driver.findElement(datePickerLocator);
            js.executeScript("arguments[0].click();", element);
        }
        
        // Wait for the page to load and validate
        explicitWait.until(ExpectedConditions.visibilityOf(datePickerHeading));
        Assert.assertTrue(datePickerHeading.isDisplayed());
        Assert.assertEquals(datePickerHeading.getText().trim(), "Date Picker");
    }

    public void selectTodaysDate() {
        // Get today's date
        java.time.LocalDate today = java.time.LocalDate.now();
        int day = today.getDayOfMonth();
        int month = today.getMonthValue();
        int year = today.getYear();
        
        // Format: MM/DD/YYYY for the date picker
        String formattedDate = String.format("%02d/%02d/%d", month, day, year);
        
        // Click on the date picker input to open calendar
        explicitWait.until(ExpectedConditions.elementToBeClickable(datePickerInput));
        datePickerInput.click();
        
        // Wait a bit for calendar to open
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        
        JavascriptExecutor js = (JavascriptExecutor) driver;
        
        // Try multiple approaches to select today's date
        // Approach 1: Look for today's date with "today" class
        try {
            WebElement todayDateElement = explicitWait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'react-datepicker__day--today') and not(contains(@class,'outside-month'))]")));
            todayDateElement.click();
            System.out.println("Selected today's date using 'today' class");
            return;
        } catch (Exception e) {
            System.out.println("Could not find today's date with 'today' class, trying alternative approach");
        }
        
        // Approach 2: Find today's date by day number in current month
        try {
            String todayXpath = String.format("//div[contains(@class,'react-datepicker__day') and not(contains(@class,'outside-month')) and text()='%d']", day);
            WebElement todayDateElement = explicitWait.until(ExpectedConditions.elementToBeClickable(By.xpath(todayXpath)));
            todayDateElement.click();
            System.out.println("Selected today's date using day number");
            return;
        } catch (Exception e) {
            System.out.println("Could not find today's date by day number, using JavaScript fallback");
        }
        
        // Approach 3: Use JavaScript to set the date directly
        try {
            js.executeScript("arguments[0].value = arguments[1];", datePickerInput, formattedDate);
            // Trigger input and change events
            js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", datePickerInput);
            js.executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", datePickerInput);
            System.out.println("Selected today's date using JavaScript: " + formattedDate);
        } catch (Exception e) {
            System.out.println("Error setting date via JavaScript: " + e.getMessage());
            throw new RuntimeException("Failed to select today's date", e);
        }
    }


    //menu
    // Note: ids like "item-7" are repeated in every sidebar group on demoqa, so locate "Menu" by its text.
    // text()='Menu' is an exact match, so it does not match "Select Menu".
    private final By menuLocator = By.xpath("//span[@class='text' and text()='Menu']");

    @FindBy(xpath = "//h1[contains(@class,'text-center') and text()='Menu']")
    private WebElement menuHeading;

    // Top-level <li> items of the menu: Main Item 1, Main Item 2, Main Item 3
    @FindBy(xpath = "//ul[@id='nav']/li")
    private List<WebElement> mainMenuItems;

    public void clickOnMenu() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        WebElement element = explicitWait.until(ExpectedConditions.presenceOfElementLocated(menuLocator));
        js.executeScript("arguments[0].scrollIntoView({behavior: 'auto', block: 'center', inline: 'center'});", element);

        try {
            explicitWait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (TimeoutException | ElementClickInterceptedException e) {
            // Never became clickable, or covered (e.g. by ads) - fall back to a JavaScript click
            js.executeScript("arguments[0].click();", element);
        }

        explicitWait.until(ExpectedConditions.urlContains("/menu"));
        explicitWait.until(ExpectedConditions.visibilityOf(menuHeading));
        Assert.assertEquals(menuHeading.getText().trim(), "Menu");
    }

    /**
     * Reads the whole menu tree and prints it.
     * Key   = main item name (e.g. "Main Item 2")
     * Value = one list of names per level below it:
     *         index 0 = sub items, index 1 = sub-sub items, ...
     *
     * Result for demoqa:
     *   "Main Item 1" -> []
     *   "Main Item 2" -> [[Sub Item, Sub Item, SUB SUB LIST »], [Sub Sub Item 1, Sub Sub Item 2]]
     *   "Main Item 3" -> []
     */
    public Map<String, List<List<String>>> printAllMenuItemsList() {

        // The result map. LinkedHashMap (not HashMap) keeps keys in the order they are added,
        // so the items come out in the same order as on the page.
        Map<String, List<List<String>>> menuItems = new LinkedHashMap<>();

        // BaseClass sets a 10 s implicit wait. With it, every findElements() that finds NOTHING
        // waits the full 10 s before returning an empty list. Items with no children (Main Item 1,
        // Sub Item, ...) hit that case, so the method would take about a minute. Turn it off for now.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);

        // try/finally: whatever happens below (even an exception), the implicit wait is restored.
        try {
            // Make sure the 3 main items are on screen before reading the menu.
            explicitWait.until(ExpectedConditions.visibilityOfAllElements(mainMenuItems));

            // mainMenuItems = the 3 top-level <li> elements of ul#nav. Visit them one by one.
            for (WebElement mainItem : mainMenuItems) {

                // Name of this main item, e.g. "Main Item 2" (text of its own <a> link).
                String mainName = linkText(mainItem);

                // One inner list per level below this main item.
                // For Main Item 2 this ends up as: [ [level 2 names], [level 3 names] ]
                List<List<String>> levels = new ArrayList<>();

                // Level 2: the <li> elements inside this main item's own <ul>.
                // "./" means "start from mainItem", so only ITS children are found.
                // Main Item 1 and 3 have no <ul>, so this list is empty and the loop below is skipped.
                List<WebElement> currentLevel = mainItem.findElements(By.xpath("./ul/li"));

                // Keep going down while the current level has items.
                while (!currentLevel.isEmpty()) {

                    // Names of the items on this level, e.g. [Sub Item, Sub Item, SUB SUB LIST »]
                    List<String> names = new ArrayList<>();

                    // Children of these items = the items of the next level down.
                    List<WebElement> nextLevel = new ArrayList<>();

                    for (WebElement item : currentLevel) {
                        // Save this item's name.
                        names.add(linkText(item));

                        // Collect its children for the next round.
                        // Only "SUB SUB LIST »" has children (Sub Sub Item 1 and 2); the rest add nothing.
                        nextLevel.addAll(item.findElements(By.xpath("./ul/li")));
                    }

                    // This level is done: store its names.
                    levels.add(names);

                    // Move one level down. When the next level is empty, the while loop stops.
                    currentLevel = nextLevel;
                }

                // Store this main item and all its levels, e.g. "Main Item 1" -> [].
                menuItems.put(mainName, levels);
            }
        } finally {
            // Put the implicit wait back to the value BaseClass uses, for the other tests.
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }

        // Print the map. forEach gives each key (mainName) and its value (levels).
        menuItems.forEach((mainName, levels) -> {
            System.out.println(mainName);
            for (int i = 0; i < levels.size(); i++) {
                // Index 0 is the first level below the main item, which is menu level 2, hence i + 2.
                System.out.println("    level " + (i + 2) + ": " + levels.get(i));
            }
        });

        // Return the map too, so the test can assert on it.
        return menuItems;
    }

    // Returns the text of the <a> link directly inside a menu <li>.
    private String linkText(WebElement menuItem) {
        // "./a" = the <a> that is a direct child of this <li> (not the links of nested items).
        // Sub items are hidden until you hover, and getText() returns "" for hidden elements.
        // textContent is the raw text in the page, whether or not it is visible.
        // trim() removes the extra spaces and line breaks around the text.
        return menuItem.findElement(By.xpath("./a")).getDomProperty("textContent").trim();
    }

    // ---------- Hover: read the sub menus the way a user sees them ----------

    // Finds the <li> of a menu item by the text of its own link, e.g. "Main Item 2".
    // li[a[...]] = an <li> whose direct <a> child has that text.
    // normalize-space() ignores extra spaces/line breaks around the text.
    // Use it only for unique names ("Sub Item" appears twice).
    private WebElement menuItem(String itemName) {
        return driver.findElement(By.xpath("//ul[@id='nav']//li[a[normalize-space()='" + itemName + "']]"));
    }

    // true if the sub menu of this item is currently shown on screen.
    public boolean isSubMenuVisible(String itemName) {
        // The links of this item's direct sub items.
        List<WebElement> subLinks = menuItem(itemName).findElements(By.xpath("./ul/li/a"));
        // No sub items -> nothing to show. Otherwise check if the first one is displayed.
        return !subLinks.isEmpty() && subLinks.get(0).isDisplayed();
    }

    /**
     * Hovers over a menu item and returns the names of its sub items using getText().
     * getText() only returns VISIBLE text, so this also proves that hovering opened the sub menu.
     *
     * To reach a deeper level, hover over the path in order:
     *   hoverOverMenuItemAndGetSubItems("Main Item 2");     -> [Sub Item, Sub Item, SUB SUB LIST »]
     *   hoverOverMenuItemAndGetSubItems("SUB SUB LIST »");  -> [Sub Sub Item 1, Sub Sub Item 2]
     * The second hover keeps Main Item 2 open, because "SUB SUB LIST »" is inside Main Item 2's <li>.
     */
    public List<String> hoverOverMenuItemAndGetSubItems(String itemName) {
        // The <a> link of the item to hover.
        WebElement link = menuItem(itemName).findElement(By.xpath("./a"));

        // Move the mouse over the link. This opens the item's sub menu.
        new Actions(driver).moveToElement(link).perform();

        // Hovering makes the page (React) re-draw the menu, so elements found BEFORE the hover
        // can become stale. So, inside the wait, find everything again each time it retries,
        // and just retry if an element gets replaced while reading it.
        WebDriverWait hoverWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        hoverWait.ignoring(StaleElementReferenceException.class);

        // until() repeats this block (every 0.5 s, up to 10 s) until it returns a non-null value.
        List<String> names = hoverWait.until(d -> {
            // Fresh lookup: the links of this item's direct sub items.
            List<WebElement> subLinks = menuItem(itemName).findElements(By.xpath("./ul/li/a"));
            if (subLinks.isEmpty()) {
                return null;                        // not there yet -> try again
            }
            List<String> visibleNames = new ArrayList<>();
            for (WebElement subLink : subLinks) {
                if (!subLink.isDisplayed()) {
                    return null;                    // sub menu not open yet -> try again
                }
                visibleNames.add(subLink.getText().trim()); // visible, so getText() works
            }
            return visibleNames;                    // all visible -> done
        });
        // If the sub menu never opened, until() throws TimeoutException and the test fails.

        System.out.println("Hovered '" + itemName + "' -> " + names);
        return names;
    }

}
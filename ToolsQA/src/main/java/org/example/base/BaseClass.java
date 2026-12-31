package org.example.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.example.utilities.ReadConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.time.Duration;
import java.util.logging.Logger;

public abstract class BaseClass {

    ReadConfig readConfig = new ReadConfig();
    String url = readConfig.getBaseUrl();
    String browser = readConfig.getBrowser();

    public static Logger logger = Logger.getLogger(BaseClass.class.getName());

    // The driver is stored in DriverManager (ThreadLocal), so each thread gets its own browser
    public static WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    public void setup() {
        WebDriver driver = createDriver();
        DriverManager.setDriver(driver);

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        //open url
        driver.get(url);
        logger.info("url opened:  "+url);
    }

    private WebDriver createDriver() {
        switch (browser.toLowerCase()) {
            case "chrome":
                /*  WebDriverManager -
 WebDriverManager is a library that helps manage WebDriver binaries (like ChromeDriver, GeckoDriver, etc.) automatically.
 It eliminates the need to manually download, set up, and specify the driver executable path in Selenium automation projects.*/
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver();

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                return new FirefoxDriver();

            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }

    public void tearDown() {
        DriverManager.quitDriver();
    }
}

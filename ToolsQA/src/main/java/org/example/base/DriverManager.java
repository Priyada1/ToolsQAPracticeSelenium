package org.example.base;

import org.openqa.selenium.WebDriver;

/**
 * Keeps one WebDriver for each thread, so tests can run in parallel
 * without sharing a browser.
 *
 * TestNG      → creates 3 threads
 * BaseClass   → opens a browser in each thread
 * ThreadLocal → keeps each browser separate
 *
 * Easy way to remember: TestNG makes the threads, ThreadLocal separates the drivers.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    // Returns null when this thread has no open browser
    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                // TestNG reuses threads, so remove the closed driver from this thread
                DRIVER.remove();
            }
        }
    }
}

package utilities;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.function.Function;

/** Condition-based waits (no fixed sleeps). */
public final class Waits {

    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration POLLING = Duration.ofMillis(250);
    private static final By LOADER = By.cssSelector(".oxd-form-loader, .oxd-loading-spinner, .oxd-table-loader");

    private Waits() {
    }

    public static <T> T until(SHAFT.GUI.WebDriver driver, Function<WebDriver, T> condition) {
        return until(driver, condition, DEFAULT_TIMEOUT);
    }

    public static <T> T until(SHAFT.GUI.WebDriver driver, Function<WebDriver, T> condition, Duration timeout) {
        return new FluentWait<>(driver.getDriver())
                .withTimeout(timeout)
                .pollingEvery(POLLING)
                .ignoring(StaleElementReferenceException.class)
                .until(condition);
    }

    public static void urlContains(SHAFT.GUI.WebDriver driver, String fragment) {
        until(driver, d -> d.getCurrentUrl().contains(fragment));
    }

    /** Document loaded and no OrangeHRM loading spinner on screen. */
    public static void pageReady(SHAFT.GUI.WebDriver driver) {
        until(driver, d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        until(driver, d -> d.findElements(LOADER).stream().noneMatch(e -> {
            try {
                return e.isDisplayed();
            } catch (StaleElementReferenceException stale) {
                return false;
            }
        }));
    }

    public static boolean isVisible(SHAFT.GUI.WebDriver driver, By locator) {
        return driver.getDriver().findElements(locator).stream().anyMatch(e -> {
            try {
                return e.isDisplayed();
            } catch (StaleElementReferenceException stale) {
                return false;
            }
        });
    }

    public static void visible(SHAFT.GUI.WebDriver driver, By locator) {
        until(driver, d -> isVisible(driver, locator));
    }
}

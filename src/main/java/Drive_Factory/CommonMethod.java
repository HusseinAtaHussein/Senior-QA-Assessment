package Drive_Factory;

import com.shaft.driver.DriverFactory;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.chrome.ChromeOptions;
import utilities.DataUtils;

import java.util.HashMap;
import java.util.Map;

/** Driver singleton, same pattern as Core-Automation-Code. One browser per test class. */
public class CommonMethod {

    private static SHAFT.GUI.WebDriver driver;

    public static void setupDriver(String browser) {
        if (driver != null) {
            return;
        }

        DriverFactory.DriverType driverType = DriverFactory.DriverType.valueOf(browser.trim().toUpperCase());

        if (driverType == DriverFactory.DriverType.CHROME) {
            ChromeOptions options = new ChromeOptions();

            Map<String, Object> prefs = new HashMap<>();
            prefs.put("credentials_enable_service", false);
            prefs.put("profile.password_manager_enabled", false);
            prefs.put("profile.password_manager_leak_detection", false);
            options.setExperimentalOption("prefs", prefs);
            options.addArguments("--disable-features=PasswordLeakDetection,PasswordCheck");
            options.addArguments("--disable-save-password-bubble");
            options.addArguments("--window-size=1920,1080");

            // Headless on Linux/CI or when headless=true
            boolean linux = System.getProperty("os.name").toLowerCase().contains("linux");
            if (linux || DataUtils.getBoolean("headless")) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--disable-gpu");
            }

            driver = new SHAFT.GUI.WebDriver(driverType, options);
        } else {
            driver = new SHAFT.GUI.WebDriver(driverType);
        }
        try {
            driver.browser().maximizeWindow();
        } catch (RuntimeException e) {
            // Chrome can report "failed to change window state" when it is already maximized;
            // the 1920x1080 window-size option above already gives the layout we need.
        }
    }

    public static SHAFT.GUI.WebDriver getDriver() {
        return driver;
    }

    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}

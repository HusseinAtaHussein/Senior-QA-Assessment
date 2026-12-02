package OrangeHRMPages.Dashboard;

import OrangeHRMPages.Common.Common_Page;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import utilities.Waits;

public class Dashboard_Page extends Common_Page {

    private final By Lbl_Header = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private final By Lbl_UserName = By.cssSelector(".oxd-userdropdown-name");

    public Dashboard_Page(SHAFT.GUI.WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        Waits.visible(driver, Lbl_Header);
        return driver.getDriver().findElement(Lbl_Header).getText().trim().equals("Dashboard");
    }

    /** Name shown in the top-right user dropdown. */
    public String loggedInUser() {
        Waits.visible(driver, Lbl_UserName);
        return driver.getDriver().findElement(Lbl_UserName).getText().trim();
    }
}

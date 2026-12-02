package OrangeHRMPages.Login;

import OrangeHRMPages.Common.Common_Page;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import utilities.DataUtils;
import utilities.Waits;

public class Login_Page extends Common_Page {

    public final By Txt_Username = By.name("username");
    public final By Txt_Password = By.name("password");
    public final By Btn_Login = By.cssSelector("button[type='submit']");
    public final By Lbl_Title = By.xpath("//h5[normalize-space()='Login']");
    public final By Lbl_InvalidCred = By.cssSelector(".oxd-alert-content-text");

    public Login_Page(SHAFT.GUI.WebDriver driver) {
        super(driver);
    }

    public Login_Page navigateTo() {
        driver.browser().navigateToURL(DataUtils.get("loginURL"));
        Waits.visible(driver, Txt_Username);
        return this;
    }

    public Login_Page enterUsername(String username) {
        driver.element().type(Txt_Username, username);
        return this;
    }

    public Login_Page enterPassword(String password) {
        driver.element().type(Txt_Password, password);
        return this;
    }

    public void clickLogin() {
        driver.element().click(Btn_Login);
    }

    public void loginWith(String username, String password) {
        enterUsername(username).enterPassword(password).clickLogin();
    }

    /** Logs in with the configured credentials and waits for the dashboard. */
    public void loginAsConfiguredUser() {
        navigateTo();
        loginWith(DataUtils.get("username"), DataUtils.get("password"));
        Waits.urlContains(driver, "/dashboard");
        Waits.pageReady(driver);
    }
}

package OrangeHRMPages.Login;

import OrangeHRMPages.Dashboard.Dashboard_Page;
import OrangeHRMPages.Login.Login_Page;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utilities.DataUtils;
import utilities.ScreenshotUtil;
import utilities.Waits;

public class LoginTest extends TestBase {

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "Login page shows username, password and Login button")
    public void loginPageDisplaysRequiredElements() {
        Login_Page login = new Login_Page(driver).navigateTo();

        SoftAssert soft = new SoftAssert();
        soft.assertTrue(login.isVisible(login.Lbl_Title), "Login title is displayed");
        soft.assertTrue(login.isVisible(login.Txt_Username), "Username field is available");
        soft.assertTrue(login.isVisible(login.Txt_Password), "Password field is available");
        soft.assertTrue(login.isVisible(login.Btn_Login), "Login button is available");
        soft.assertAll();
    }

    @Test(priority = 2, groups = {"smoke", "regression"},
            description = "Valid credentials land on the dashboard and show the logged-in user")
    public void loginWithValidCredentials() {
        Login_Page login = new Login_Page(driver).navigateTo();
        login.loginWith(DataUtils.get("username"), DataUtils.get("password"));
        Waits.urlContains(driver, "/dashboard");
        Waits.pageReady(driver);

        Dashboard_Page dashboard = new Dashboard_Page(driver);
        Assert.assertTrue(dashboard.isDisplayed(), "Dashboard heading is displayed");
        Assert.assertFalse(dashboard.loggedInUser().isBlank(), "Logged-in user name is displayed");

        ScreenshotUtil.checkpoint(driver, "01_login_dashboard");
    }

    @Test(priority = 3, groups = {"regression"},
            description = "Invalid password is rejected and the user stays on the login page")
    public void loginWithInvalidPassword() {
        driver.browser().deleteAllCookies();
        Login_Page login = new Login_Page(driver).navigateTo();
        login.loginWith(DataUtils.get("username"), "wrong-" + System.nanoTime());

        Waits.visible(driver, login.Lbl_InvalidCred);
        Assert.assertTrue(driver.getDriver().findElement(login.Lbl_InvalidCred).getText().contains("Invalid credentials"),
                "Invalid credentials message is displayed");
        Assert.assertTrue(driver.getDriver().getCurrentUrl().contains("/auth/login"), "User stays on the login page");
    }
}

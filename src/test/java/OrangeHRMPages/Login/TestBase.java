package OrangeHRMPages.Login;

import Drive_Factory.CommonMethod;
import com.shaft.driver.SHAFT;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import utilities.DataUtils;

/**
 * Starts one browser per test class. alwaysRun=true is required: when a group filter such as
 * -Dgroups=smoke is used, TestNG would otherwise skip config methods that have no group.
 */
@Listeners({listeners.TestListener.class, listeners.ExecutionReport.class})
public class TestBase {

    protected SHAFT.GUI.WebDriver driver;

    @BeforeClass(alwaysRun = true)
    public void setupBrowser() {
        CommonMethod.setupDriver(DataUtils.get("browser"));
        driver = CommonMethod.getDriver();
    }

    @AfterClass(alwaysRun = true)
    public void quitBrowser() {
        CommonMethod.quitDriver();
    }
}

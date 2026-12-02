package OrangeHRMPages.PIM;

import OrangeHRMPages.Common.Common_Page;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import utilities.Waits;

/** Personal Details tab of an employee record. */
public class EmployeeDetails_Page extends Common_Page {

    private final By Txt_FirstName = By.name("firstName");
    private final By Txt_MiddleName = By.name("middleName");
    private final By Txt_LastName = By.name("lastName");
    private final By Btn_SavePersonal = By.xpath("(//button[@type='submit'])[1]");

    public EmployeeDetails_Page(SHAFT.GUI.WebDriver driver) {
        super(driver);
    }

    /** Waits until the form is populated (the fields are empty while the record loads). */
    public EmployeeDetails_Page waitUntilLoaded() {
        Waits.urlContains(driver, "/pim/viewPersonalDetails");
        waitForValue(Txt_LastName);
        Waits.pageReady(driver);
        return this;
    }

    public String firstName() {
        return waitForValue(Txt_FirstName);
    }

    public String middleName() {
        return valueOf(Txt_MiddleName);
    }

    public String lastName() {
        return waitForValue(Txt_LastName);
    }

    public String employeeId() {
        return waitForValue(inputByLabel("Employee Id"));
    }

    public String otherId() {
        return valueOf(inputByLabel("Other Id"));
    }

    public String currentUrl() {
        return driver.getDriver().getCurrentUrl();
    }

    public EmployeeDetails_Page editName(String first, String last) {
        typeInto(Txt_FirstName, first);
        typeInto(Txt_LastName, last);
        return this;
    }

    public EmployeeDetails_Page editOtherId(String otherId) {
        typeInto(inputByLabel("Other Id"), otherId);
        return this;
    }

    public void save() {
        driver.element().click(Btn_SavePersonal);
    }

    public void refresh() {
        driver.browser().refreshCurrentPage();
        waitUntilLoaded();
    }
}

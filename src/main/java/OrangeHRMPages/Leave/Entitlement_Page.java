package OrangeHRMPages.Leave;

import OrangeHRMPages.Common.Common_Page;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import utilities.Waits;

import java.util.List;

/**
 * Leave -> Entitlements -> Add Entitlements. A leave can only be requested when the employee has a
 * balance for the leave type, so the test grants one to its own (temporary) employee first.
 */
public class Entitlement_Page extends Common_Page {

    private final By Btn_Save = By.cssSelector("button[type='submit']");
    private final By Btn_Confirm = By.xpath("//button[normalize-space()='Confirm']");

    public Entitlement_Page(SHAFT.GUI.WebDriver driver) {
        super(driver);
    }

    public Entitlement_Page open() {
        openMainMenu("Leave");
        openDropdownTab("Entitlements", "Add Entitlements");
        Waits.visible(driver, Btn_Save);
        return this;
    }

    /**
     * Grants {@code days} of a leave type to the employee. Uses the preferred type when it exists,
     * otherwise the first available one. Returns the leave type actually used.
     */
    public String addEntitlement(String employeeTyped, String employeePick, String preferredType, String days) {
        autocomplete("Employee Name", employeeTyped, employeePick);
        List<String> types = selectOptions("Leave Type");
        String type = types.contains(preferredType) ? preferredType : types.get(0);
        driver.element().click(By.xpath("//div[@role='listbox']//span[normalize-space()='" + type + "']"));
        // the entitlement input is the last text input of the form
        typeInto(By.xpath("//label[normalize-space()='Entitlement']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' oxd-input-group ')][1]//input"), days);
        driver.element().click(Btn_Save);
        Waits.visible(driver, Btn_Confirm);
        driver.element().click(Btn_Confirm);
        return type;
    }
}

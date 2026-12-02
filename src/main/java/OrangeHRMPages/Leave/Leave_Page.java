package OrangeHRMPages.Leave;

import OrangeHRMPages.Common.Common_Page;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.TestDataGenerator;
import utilities.Waits;

import java.time.LocalDate;
import java.util.List;

/** Leave -> Assign Leave (submit a request for an employee) and Leave -> Leave List (find it again). */
public class Leave_Page extends Common_Page {

    private final By Btn_Submit = By.cssSelector("button[type='submit']");
    private final By Btn_ConfirmDialog = By.xpath("//div[contains(@class,'oxd-dialog')]//button[normalize-space()='Ok' or normalize-space()='Confirm']");
    private final By Rows = By.cssSelector(".oxd-table-body .oxd-table-card");

    public Leave_Page(SHAFT.GUI.WebDriver driver) {
        super(driver);
    }

    // ---------- submit ----------
    public Leave_Page openAssignLeave() {
        openMainMenu("Leave");
        openTopTab("Assign Leave");
        Waits.visible(driver, Btn_Submit);
        return this;
    }

    /** Date format of this environment, read from the field placeholder (e.g. yyyy-dd-mm). */
    private String datePlaceholder() {
        By from = inputByLabel("From Date");
        Waits.visible(driver, from);
        return driver.getDriver().findElement(from).getAttribute("placeholder");
    }

    public void assignLeave(String employeeTyped, String employeePick, String leaveType, LocalDate from, LocalDate to) {
        autocomplete("Employee Name", employeeTyped, employeePick);
        selectOption("Leave Type", leaveType);
        String placeholder = datePlaceholder();
        typeInto(inputByLabel("From Date"), TestDataGenerator.format(from, placeholder));
        typeInto(inputByLabel("To Date"), TestDataGenerator.format(to, placeholder));
        // close any open date picker and let the "duration/partial days" section settle
        driver.getDriver().findElement(By.cssSelector(".orangehrm-card-container, .oxd-form")).click();
        Waits.pageReady(driver);
        driver.element().click(Btn_Submit);
        if (isVisible(Btn_ConfirmDialog)) {
            driver.element().click(Btn_ConfirmDialog);
        }
    }

    // ---------- find ----------
    public Leave_Page openLeaveList() {
        openMainMenu("Leave");
        openTopTab("Leave List");
        Waits.visible(driver, Btn_Submit);
        return this;
    }

    /** Searches the Leave List for the employee in the given period, with every status ticked. */
    public Leave_Page searchLeave(String employeeTyped, String employeePick, LocalDate from, LocalDate to) {
        String placeholder = datePlaceholder();
        typeInto(inputByLabel("From Date"), TestDataGenerator.format(from, placeholder));
        typeInto(inputByLabel("To Date"), TestDataGenerator.format(to, placeholder));
        selectAllStatuses();
        autocomplete("Employee Name", employeeTyped, employeePick);
        driver.element().click(Btn_Submit);
        Waits.pageReady(driver);
        Waits.until(driver, d -> !d.findElements(Rows).isEmpty()
                || !d.findElements(By.xpath("//*[contains(text(),'No Records Found')]")).isEmpty());
        return this;
    }

    private void selectAllStatuses() {
        By box = By.xpath("//label[normalize-space()='Show Leave with Status']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' oxd-input-group ')][1]//div[contains(@class,'oxd-multiselect-wrapper')]");
        driver.element().click(box);
        for (String status : new String[]{"Rejected", "Cancelled", "Pending Approval", "Scheduled", "Taken"}) {
            By option = By.xpath("//div[@role='listbox']//span[normalize-space()='" + status + "']");
            if (Waits.isVisible(driver, option)) {
                driver.element().click(option);
            }
        }
        // close the dropdown
        driver.element().click(By.xpath("//label[normalize-space()='Show Leave with Status']"));
    }

    /** Text of every listed leave row, e.g. "2026-12-16 Automation Test Smith CAN - Personal (5.00) 1.00 Scheduled (1.00)". */
    public List<String> listedLeaves() {
        return driver.getDriver().findElements(Rows).stream().map(WebElement::getText).map(t -> t.replace("\n", " ")).toList();
    }
}

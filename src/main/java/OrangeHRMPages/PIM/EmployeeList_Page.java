package OrangeHRMPages.PIM;

import OrangeHRMPages.Common.Common_Page;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.Waits;

import java.util.List;

/** PIM -> Employee List. Rows are always located by their content, never by position. */
public class EmployeeList_Page extends Common_Page {

    private final By Btn_Search = By.xpath("//button[normalize-space()='Search']");
    private final By Rows = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By Lbl_RecordsFound = By.xpath("//span[contains(normalize-space(),'Records Found') or contains(normalize-space(),'Record Found') or contains(normalize-space(),'No Records Found')]");
    private final By Btn_ConfirmDelete = By.xpath("//button[normalize-space()='Yes, Delete']");

    /** One parsed table row. */
    public record EmployeeRow(String id, String firstAndMiddleName, String lastName) {
        public String fullName() {
            return (firstAndMiddleName + " " + lastName).trim();
        }
    }

    public EmployeeList_Page(SHAFT.GUI.WebDriver driver) {
        super(driver);
    }

    public EmployeeList_Page open() {
        openMainMenu("PIM");
        openTopTab("Employee List");
        Waits.visible(driver, Btn_Search);
        return this;
    }

    private By nameField() {
        return inputByLabel("Employee Name");
    }

    private By idField() {
        return inputByLabel("Employee Id");
    }

    public EmployeeList_Page searchByName(String name) {
        typeInto(nameField(), name);
        return runSearch();
    }

    public EmployeeList_Page searchById(String id) {
        typeInto(idField(), id);
        return runSearch();
    }

    private EmployeeList_Page runSearch() {
        driver.element().click(Btn_Search);
        Waits.pageReady(driver);
        Waits.visible(driver, Lbl_RecordsFound);
        return this;
    }

    public List<EmployeeRow> rows() {
        return driver.getDriver().findElements(Rows).stream().map(this::parse).toList();
    }

    private EmployeeRow parse(WebElement row) {
        List<WebElement> cells = row.findElements(By.cssSelector("div[role='cell']"));
        // cells: [checkbox][Id][First (& Middle) Name][Last Name][Job Title]...
        return new EmployeeRow(cells.get(1).getText().trim(), cells.get(2).getText().trim(), cells.get(3).getText().trim());
    }

    /** First row currently listed (used only to discover an existing employee, not to click by index). */
    public EmployeeRow firstListedEmployee() {
        Waits.until(driver, d -> !d.findElements(Rows).isEmpty());
        return rows().get(0);
    }

    private By rowByLastName(String lastName) {
        return By.xpath("//div[@class='oxd-table-card'][.//div[@role='cell'][normalize-space()='" + lastName + "']]");
    }

    public boolean hasEmployeeWithLastName(String lastName) {
        return rows().stream().anyMatch(r -> r.lastName().equals(lastName));
    }

    /** Opens the record of the row whose last name matches. */
    public void openEmployee(String lastName) {
        Waits.visible(driver, rowByLastName(lastName));
        driver.element().click(By.xpath("(//div[@class='oxd-table-card'][.//div[@role='cell'][normalize-space()='" + lastName + "']]//div[@role='cell'])[3]"));
        Waits.urlContains(driver, "/pim/viewPersonalDetails");
        Waits.pageReady(driver);
    }

    /** Deletes the row whose last name matches (used for test-data cleanup). */
    public void deleteEmployee(String lastName) {
        By trash = By.xpath("//div[@class='oxd-table-card'][.//div[@role='cell'][normalize-space()='" + lastName + "']]//button[.//i[contains(@class,'bi-trash')]]");
        Waits.visible(driver, trash);
        driver.element().click(trash);
        Waits.visible(driver, Btn_ConfirmDelete);
        driver.element().click(Btn_ConfirmDelete);
        Waits.pageReady(driver);
    }
}

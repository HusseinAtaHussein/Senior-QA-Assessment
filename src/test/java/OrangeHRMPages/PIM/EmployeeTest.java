package OrangeHRMPages.PIM;

import OrangeHRMPages.Login.Login_Page;
import OrangeHRMPages.Login.TestBase;
import OrangeHRMPages.PIM.EmployeeList_Page.EmployeeRow;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utilities.ScreenshotUtil;
import utilities.TestDataGenerator;
import utilities.Waits;

import java.util.List;

/**
 * PIM scenarios. The methods share one employee created by the test itself, so they are chained with
 * dependsOnMethods; the employee is deleted in the @AfterClass cleanup.
 */
public class EmployeeTest extends TestBase {

    // state of the employee created by this class
    private String firstName;
    private final String middleName = "Test";
    private String lastName;
    private String employeeId;
    private boolean created;

    @BeforeClass(alwaysRun = true)
    public void login() {
        new Login_Page(driver).loginAsConfiguredUser();
    }

    @Test(priority = 1, groups = {"smoke", "regression"},
            description = "Search an existing employee by name and validate the results")
    public void searchExistingEmployee() {
        EmployeeList_Page list = new EmployeeList_Page(driver).open();

        // Discover an existing employee dynamically instead of hard-coding a name or a row number.
        EmployeeRow existing = list.firstListedEmployee();
        String searchName = existing.firstAndMiddleName().split("\\s+")[0];

        list.searchByName(searchName);
        List<EmployeeRow> results = list.rows();

        Assert.assertFalse(results.isEmpty(), "Search results are displayed for '" + searchName + "'");
        for (EmployeeRow row : results) {
            Assert.assertTrue(row.fullName().toLowerCase().contains(searchName.toLowerCase()),
                    "Returned employee '" + row.fullName() + "' matches the search '" + searchName + "'");
            Assert.assertFalse(row.id().isBlank(), "Employee Id is displayed for " + row.fullName());
            Assert.assertFalse(row.lastName().isBlank(), "Last name is displayed for " + row.fullName());
        }
    }

    @Test(priority = 2, groups = {"smoke", "regression"}, dependsOnMethods = "searchExistingEmployee",
            description = "Create an employee with generated data and verify the success message and Employee Id")
    public void addEmployee() {
        firstName = "Automation";
        lastName = TestDataGenerator.uniqueLastName();

        AddEmployee_Page add = new AddEmployee_Page(driver).open();
        String generatedId = add.generatedEmployeeId();
        add.fillName(firstName, middleName, lastName).save();
        created = true; // from here the record exists and must be cleaned up

        String toast = add.waitForToast();
        Assert.assertTrue(toast.contains("Success"), "Success notification is displayed, got: " + toast);

        EmployeeDetails_Page details = new EmployeeDetails_Page(driver).waitUntilLoaded();
        employeeId = details.employeeId();
        Assert.assertFalse(employeeId.isBlank(), "Employee Id is generated/displayed");
        Assert.assertEquals(employeeId, generatedId, "Employee Id matches the one offered on the Add form");
        ScreenshotUtil.checkpoint(driver, "02_employee_created");
    }

    @Test(priority = 3, groups = {"smoke", "regression"}, dependsOnMethods = "addEmployee",
            description = "The new employee is persisted: found in the list and the opened record shows the same data")
    public void verifyEmployeePersisted() {
        // Go through the list (a fresh server round trip) instead of trusting the post-save page.
        EmployeeList_Page list = new EmployeeList_Page(driver).open();
        list.searchByName(lastName);

        EmployeeRow row = list.rows().stream()
                .filter(r -> r.lastName().equals(lastName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Employee '" + lastName + "' was not found in the Employee List"));
        Assert.assertEquals(row.id(), employeeId, "Employee Id in the list matches");
        Assert.assertEquals(row.firstAndMiddleName(), firstName + " " + middleName, "Name in the list matches");

        list.openEmployee(lastName);
        EmployeeDetails_Page details = new EmployeeDetails_Page(driver).waitUntilLoaded();
        Assert.assertEquals(details.firstName(), firstName, "First name persisted");
        Assert.assertEquals(details.middleName(), middleName, "Middle name persisted");
        Assert.assertEquals(details.lastName(), lastName, "Last name persisted");
        Assert.assertEquals(details.employeeId(), employeeId, "Employee Id persisted and populated");
    }

    @Test(priority = 4, groups = {"regression"}, dependsOnMethods = "verifyEmployeePersisted",
            description = "Edit the employee and verify the change after save, refresh and navigating away")
    public void editEmployeeAndValidatePersistence() {
        String newFirst = "Updated" + TestDataGenerator.uniqueSuffix();
        String newLast = lastName + "X";
        String newOtherId = "OT" + TestDataGenerator.uniqueSuffix();

        EmployeeDetails_Page details = new EmployeeDetails_Page(driver).waitUntilLoaded();
        Assert.assertNotEquals(newFirst, firstName, "New first name differs from the original");
        details.editName(newFirst, newLast).editOtherId(newOtherId);
        details.save();

        String toast = details.waitForToast();
        Assert.assertTrue(toast.contains("Success"), "Success notification is displayed, got: " + toast);
        lastName = newLast; // keep cleanup pointing at the renamed record
        firstName = newFirst;
        assertDetails(details, newFirst, newLast, newOtherId, "after saving");

        // 1) after refreshing the page
        details.refresh();
        assertDetails(details, newFirst, newLast, newOtherId, "after refresh");

        // 2) after navigating away and returning to the record through the list
        EmployeeList_Page list = new EmployeeList_Page(driver).open();
        list.searchByName(newLast);
        list.openEmployee(newLast);
        details.waitUntilLoaded();
        assertDetails(details, newFirst, newLast, newOtherId, "after navigating away and back");
        Assert.assertEquals(details.employeeId(), employeeId, "Employee Id unchanged");

        ScreenshotUtil.checkpoint(driver, "03_employee_updated");
    }

    private void assertDetails(EmployeeDetails_Page details, String first, String last, String otherId, String when) {
        Assert.assertEquals(details.firstName(), first, "First name " + when);
        Assert.assertEquals(details.lastName(), last, "Last name " + when);
        Assert.assertEquals(details.otherId(), otherId, "Other Id " + when);
    }

    /** Test-data cleanup: delete the employee created by this class. Never fails the run. */
    @AfterClass(alwaysRun = true)
    public void deleteCreatedEmployee() {
        if (!created || driver == null) {
            return;
        }
        try {
            EmployeeList_Page list = new EmployeeList_Page(driver).open();
            list.searchByName(lastName);
            list.deleteEmployee(lastName);
            System.out.println("Cleanup: deleted employee " + lastName);
        } catch (RuntimeException e) {
            System.err.println("Cleanup WARNING: could not delete employee '" + lastName + "' (id " + employeeId + "): " + e.getMessage());
        }
    }
}

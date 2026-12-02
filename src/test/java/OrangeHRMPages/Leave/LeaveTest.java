package OrangeHRMPages.Leave;

import OrangeHRMPages.Login.Login_Page;
import OrangeHRMPages.Login.TestBase;
import OrangeHRMPages.PIM.AddEmployee_Page;
import OrangeHRMPages.PIM.EmployeeList_Page;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utilities.DataUtils;
import utilities.ScreenshotUtil;
import utilities.TestDataGenerator;

import java.time.LocalDate;

/**
 * Leave scenario. A leave needs a balance, and the shared demo admin has none, so the class creates its
 * own temporary employee, grants an entitlement, submits the leave and finds it again.
 * Deleting the employee in @AfterClass also removes the entitlement and the leave.
 */
public class LeaveTest extends TestBase {

    private final String firstName = "Automation";
    private String lastName;
    private boolean employeeCreated;
    private String leaveType;
    private LocalDate leaveDate;

    @BeforeClass(alwaysRun = true)
    public void loginAndCreateEmployee() {
        new Login_Page(driver).loginAsConfiguredUser();
        lastName = TestDataGenerator.uniqueLastName();
        AddEmployee_Page add = new AddEmployee_Page(driver).open();
        add.fillName(firstName, "Leave", lastName).save();
        employeeCreated = true;
        Assert.assertTrue(add.waitForToast().contains("Success"), "Temporary employee created for the leave test");
    }

    @Test(priority = 1, groups = {"regression"},
            description = "Submit a leave request for a future weekday and verify the success message")
    public void submitLeaveRequest() {
        leaveDate = TestDataGenerator.nextWeekday(DataUtils.getInt("leave.daysFromToday"));

        Entitlement_Page entitlement = new Entitlement_Page(driver).open();
        leaveType = entitlement.addEntitlement(lastName, lastName, DataUtils.get("leave.type"),
                DataUtils.get("leave.entitlement.days"));
        Assert.assertTrue(entitlement.waitForToast().contains("Success"), "Leave entitlement saved");

        Leave_Page leave = new Leave_Page(driver).openAssignLeave();
        leave.assignLeave(lastName, lastName, leaveType, leaveDate, leaveDate);
        String toast = leave.waitForToast();
        Assert.assertTrue(toast.contains("Success"), "Success notification is displayed, got: " + toast);
    }

    @Test(priority = 2, groups = {"regression"}, dependsOnMethods = "submitLeaveRequest",
            description = "The submitted leave can be located afterwards in the Leave List")
    public void locateSubmittedLeave() {
        Leave_Page leave = new Leave_Page(driver).openLeaveList();
        leave.searchLeave(lastName, lastName, leaveDate, leaveDate);

        boolean found = leave.listedLeaves().stream()
                .anyMatch(row -> row.contains(lastName) && row.contains(leaveType));
        Assert.assertTrue(found, "Leave of '" + lastName + "' (" + leaveType + ") is listed. Rows: " + leave.listedLeaves());
        ScreenshotUtil.checkpoint(driver, "04_leave_request");
    }

    /** Test-data cleanup: deleting the employee also removes the entitlement and the leave. */
    @AfterClass(alwaysRun = true)
    public void deleteCreatedEmployee() {
        if (!employeeCreated || driver == null) {
            return;
        }
        try {
            EmployeeList_Page list = new EmployeeList_Page(driver).open();
            list.searchByName(lastName);
            list.deleteEmployee(lastName);
            System.out.println("Cleanup: deleted employee " + lastName);
        } catch (RuntimeException e) {
            System.err.println("Cleanup WARNING: could not delete employee '" + lastName + "': " + e.getMessage());
        }
    }
}

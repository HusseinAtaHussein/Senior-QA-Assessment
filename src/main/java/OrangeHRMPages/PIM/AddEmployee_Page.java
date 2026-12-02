package OrangeHRMPages.PIM;

import OrangeHRMPages.Common.Common_Page;
import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import utilities.Waits;

public class AddEmployee_Page extends Common_Page {

    private final By Txt_FirstName = By.name("firstName");
    private final By Txt_MiddleName = By.name("middleName");
    private final By Txt_LastName = By.name("lastName");
    private final By Btn_Save = By.cssSelector("button[type='submit']");

    public AddEmployee_Page(SHAFT.GUI.WebDriver driver) {
        super(driver);
    }

    public AddEmployee_Page open() {
        openMainMenu("PIM");
        openTopTab("Add Employee");
        Waits.visible(driver, Txt_FirstName);
        // The app fills the next free Employee Id once the form has finished loading; typing before that
        // can be wiped by the re-render, leaving the required last name empty and the save rejected.
        generatedEmployeeId();
        Waits.pageReady(driver);
        return this;
    }

    /** The Employee Id field is pre-filled by the application with the next free id. */
    public String generatedEmployeeId() {
        return waitForValue(inputByLabel("Employee Id"));
    }

    public AddEmployee_Page fillName(String first, String middle, String last) {
        typeAndVerify(Txt_FirstName, first);
        typeAndVerify(Txt_MiddleName, middle);
        typeAndVerify(Txt_LastName, last);
        return this;
    }

    /** Types a value and retries until the field really holds it (a re-render can wipe typed text). */
    private void typeAndVerify(By field, String text) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            typeInto(field, text);
            if (text.equals(driver.getDriver().findElement(field).getAttribute("value"))) {
                return;
            }
        }
        throw new AssertionError("Could not enter '" + text + "' into " + field);
    }

    /** Saves and waits for the personal-details page of the new employee. */
    public void save() {
        armToastCapture(); // the success toast may be gone by the time the redirect finishes
        driver.element().click(Btn_Save);
        // Saving can be slow on the shared demo server, so allow more than the default 20 seconds.
        try {
            Waits.until(driver, d -> d.getCurrentUrl().contains("/pim/viewPersonalDetails"),
                    java.time.Duration.ofSeconds(60));
        } catch (org.openqa.selenium.TimeoutException e) {
            // Say why the save did not go through instead of only reporting a timeout.
            String errors = driver.getDriver()
                    .findElements(By.cssSelector(".oxd-input-field-error-message, .oxd-toast")).stream()
                    .map(el -> el.getText().replace("\n", " ").trim()).filter(t -> !t.isBlank())
                    .collect(java.util.stream.Collectors.joining(" | "));
            throw new AssertionError("Employee was not saved within 60s at " + driver.getDriver().getCurrentUrl()
                    + (errors.isEmpty() ? " (no validation message on the page)" : " - page shows: " + errors), e);
        }
    }
}

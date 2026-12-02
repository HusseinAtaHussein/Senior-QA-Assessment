# OrangeHRM Automation (Senior QA Assessment)

UI automation for https://opensource-demo.orangehrmlive.com/ covering login, employee search, add / edit employee with persistence checks, and a leave request. It follows the stack and layout of `Core-Automation-Code`.

## Prerequisites

| Tool | Version |
|---|---|
| Java (JDK) | 17 or newer (compiled for 17; tested toolchain: JDK 21) |
| Maven | 3.9+ |
| Browser | Google Chrome (driver is resolved automatically by SHAFT/Selenium) |
| Network | Access to the demo site and, on first run, to download the chromedriver |

## Technologies

Java 17, Maven, SHAFT Engine 7.4 (Selenium wrapper), TestNG, Allure results, Extent HTML report, JavaFaker, AspectJ (SHAFT weaving).

## Architecture

Page Object Model with a thin driver factory.

- `Drive_Factory/CommonMethod`: one browser per test class (singleton), headless when `headless=true` or on Linux.
- `OrangeHRMPages/*`: page objects. `Common_Page` holds shared widgets (menu, tabs, labelled inputs, dropdowns, autocomplete, toast). Elements are found by label or content, never by row index.
- `utilities/*`: `DataUtils` (configuration), `Waits` (condition based waits, no sleeps), `TestDataGenerator` (unique names, weekday dates), `ScreenshotUtil`.
- Tests extend `TestBase`, which starts and stops the browser and registers the failure-screenshot listener.

## Project structure

```
pom.xml
testng.xml                          full suite
src/main/java/
  Drive_Factory/CommonMethod.java
  OrangeHRMPages/{Common,Login,Dashboard,PIM,Leave}/   page objects
  utilities/                        DataUtils, Waits, TestDataGenerator, ScreenshotUtil
src/main/resources/properties/      TestNG.properties, Reporting.properties (SHAFT)
src/test/java/
  OrangeHRMPages/Login/             TestBase, LoginTest
  OrangeHRMPages/PIM/               EmployeeTest
  OrangeHRMPages/Leave/             LeaveTest
  listeners/TestListener.java       screenshot on failure
src/test/resources/Environment.properties   configuration
screenshots/                        4 checkpoint screenshots
reports/                            example execution report
```

## Configuration

All settings live in `src/test/resources/Environment.properties` (`loginURL`, `browser`, `headless`, `username`, `password`, leave settings). Nothing is hard-coded in the tests.

Any key can be overridden without editing the file:

```
mvn test -Dpassword=...               # JVM property
set ORANGEHRM_PASSWORD=...            # environment variable (ORANGEHRM_ + upper-case key)
```

The committed credentials are the public demo credentials shown on the OrangeHRM login page. For any non-demo environment supply them through the environment variable or `-D`, not the file.

## Running tests

```
mvn test                              # whole suite (testng.xml)
mvn test -Dtest=EmployeeTest          # one test class
mvn test -Dtest=EmployeeTest#addEmployee   # one test method
mvn test -DsuiteXmlFile=testng.xml    # a TestNG suite file
mvn test -Dgroups=smoke               # a group
mvn test -Dgroups=regression
mvn test -Dheadless=true              # no browser window
```

Groups: **smoke** = login page check, valid login, employee search, add employee, employee persisted. **regression** = everything (smoke plus invalid login, edit/persistence, leave).

Note: `EmployeeTest` methods are chained (`dependsOnMethods`) because they work on the employee the class creates. Running only `editEmployeeAndValidatePersistence` therefore also runs the methods it depends on.

## Reports and evidence

- **Extent HTML report**: `extent-reports/ExtentReports_<timestamp>.html` (test name, status, duration, failure details). Example copy in `reports/`.
- **Allure**: results are written to `allure-results/`. View with `allure serve allure-results` (requires the Allure CLI).
- **Failure screenshots**: taken automatically by `TestListener` into `target/screenshots/failures/`, and attached to the Allure results.
- **Checkpoint screenshots** (`screenshots/`, overwritten each run):
  1. `01_login_dashboard.png` dashboard after login
  2. `02_employee_created.png` new employee with success toast
  3. `03_employee_updated.png` employee after edit, verified after refresh and navigation
  4. `04_leave_request.png` submitted leave found in the Leave List

## Test-data strategy

- **Unique generated data**: employee last names are generated per run (Faker surname plus timestamp), so runs never collide and nothing is permanently hard-coded. Leave dates are calculated (first weekday N days ahead, `leave.daysFromToday`), and the date format is read from the field placeholder.
- **Cleanup**: each class that creates an employee deletes it in `@AfterClass(alwaysRun = true)`, also when tests fail. Cleanup problems are logged as warnings and never fail the run.
- **Leave data**: a leave needs a balance and the shared demo admin has none, so `LeaveTest` creates its own temporary employee, grants an entitlement, assigns the leave, and finds it in the Leave List. Deleting the employee also removes the entitlement and leave, so nothing is left behind. "Assign Leave" is used instead of "Apply" because Apply only works for the logged-in user's own balance; modifying the shared admin's balance would pollute the environment.
- **Existing data is read-only**: the employee search test discovers an existing employee at run time and only reads it.
- **Limits**: the demo site is shared and resets periodically. If a run is killed before `@AfterClass`, one `Automation ...` employee can remain; the recognisable name makes it easy to find and delete.

## Known limitation on locked-down Windows machines

If Windows Application Control / AppLocker blocks `chromedriver.exe` (`CreateProcess error=4551`), no Selenium project can start Chrome on that machine. Ask IT to allow the driver, or run on a machine/CI agent where it is permitted.

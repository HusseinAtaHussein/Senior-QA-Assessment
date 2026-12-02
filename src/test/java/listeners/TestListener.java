package listeners;

import Drive_Factory.CommonMethod;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utilities.ScreenshotUtil;

import java.nio.file.Path;

/** Captures a screenshot automatically whenever a test fails. */
public class TestListener implements ITestListener {

    /** Result attribute holding the failure screenshot path, read by {@link ExecutionReport}. */
    public static final String SCREENSHOT_ATTRIBUTE = "failureScreenshot";

    @Override
    public void onTestFailure(ITestResult result) {
        if (CommonMethod.getDriver() == null) {
            return;
        }
        String name = result.getTestClass().getRealClass().getSimpleName() + "_" + result.getMethod().getMethodName();
        Path file = ScreenshotUtil.save(CommonMethod.getDriver(), ScreenshotUtil.FAILURE_DIR, "FAILED_" + name);
        if (file != null) {
            result.setAttribute(SCREENSHOT_ATTRIBUTE, file.toAbsolutePath().toString());
        }
    }
}

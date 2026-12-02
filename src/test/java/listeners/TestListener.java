package listeners;

import Drive_Factory.CommonMethod;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utilities.ScreenshotUtil;

/** Captures a screenshot automatically whenever a test fails. */
public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        if (CommonMethod.getDriver() == null) {
            return;
        }
        String name = result.getTestClass().getRealClass().getSimpleName() + "_" + result.getMethod().getMethodName();
        ScreenshotUtil.save(CommonMethod.getDriver(), ScreenshotUtil.FAILURE_DIR, "FAILED_" + name);
    }
}

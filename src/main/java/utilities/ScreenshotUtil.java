package utilities;

import com.shaft.driver.SHAFT;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ScreenshotUtil {

    /** Checkpoint evidence kept in the repository (overwritten on each run). */
    public static final Path CHECKPOINT_DIR = Paths.get("screenshots");
    /** Failure evidence, generated per run and not committed. */
    public static final Path FAILURE_DIR = Paths.get("target", "screenshots", "failures");

    private ScreenshotUtil() {
    }

    /** Saves screenshots/<name>.png and attaches it to the Allure/Extent evidence. */
    public static void checkpoint(SHAFT.GUI.WebDriver driver, String name) {
        save(driver, CHECKPOINT_DIR, name);
    }

    public static Path save(SHAFT.GUI.WebDriver driver, Path dir, String name) {
        try {
            byte[] png = ((TakesScreenshot) driver.getDriver()).getScreenshotAs(OutputType.BYTES);
            Files.createDirectories(dir);
            Path file = dir.resolve(name + ".png");
            Files.write(file, png);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), ".png");
            return file;
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not capture screenshot '" + name + "': " + e.getMessage());
            return null;
        }
    }
}

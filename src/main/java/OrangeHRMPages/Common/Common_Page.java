package OrangeHRMPages.Common;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utilities.Waits;

import java.util.List;

/** Shared OrangeHRM widgets: side menu, top tabs, labelled inputs, dropdowns, autocomplete, toast. */
public class Common_Page {

    protected final SHAFT.GUI.WebDriver driver;

    protected static final By Toast = By.cssSelector(".oxd-toast");
    protected static final By AutocompleteOption = By.cssSelector(".oxd-autocomplete-dropdown .oxd-autocomplete-option");

    public Common_Page(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- navigation ----------
    public void openMainMenu(String name) {
        driver.element().click(By.xpath("//a[contains(@class,'oxd-main-menu-item')][normalize-space()='" + name + "']"));
        Waits.pageReady(driver);
    }

    public void openTopTab(String name) {
        driver.element().click(By.xpath("//nav[@aria-label='Topbar Menu']//a[normalize-space()='" + name + "']"));
        Waits.pageReady(driver);
    }

    /** For tabs that open a dropdown, e.g. Entitlements -> Add Entitlements. */
    public void openDropdownTab(String parent, String item) {
        driver.element().click(By.xpath("//nav[@aria-label='Topbar Menu']//li[.//span[normalize-space()='" + parent + "']]"));
        driver.element().click(By.xpath("//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()='" + item + "']"));
        Waits.pageReady(driver);
    }

    // ---------- labelled fields ----------
    protected By inputByLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' oxd-input-group ')][1]//input");
    }

    protected By selectByLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']/ancestor::div[contains(concat(' ',normalize-space(@class),' '),' oxd-input-group ')][1]//div[contains(@class,'oxd-select-text-input')]");
    }

    protected void typeInto(By locator, String text) {
        // OrangeHRM inputs ignore programmatic clear in some builds: select-all + delete first.
        Waits.visible(driver, locator);
        Waits.pageReady(driver); // a loading overlay would intercept the click
        WebElement el = driver.getDriver().findElement(locator);
        el.click();
        el.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.DELETE);
        el.sendKeys(text);
    }

    protected String valueOf(By locator) {
        Waits.visible(driver, locator);
        return driver.getDriver().findElement(locator).getAttribute("value");
    }

    /** Waits until the input has a non-empty value (e.g. auto generated Employee Id) and returns it. */
    protected String waitForValue(By locator) {
        return Waits.until(driver, d -> {
            List<WebElement> found = d.findElements(locator);
            if (found.isEmpty()) {
                return null;
            }
            String v = found.get(0).getAttribute("value");
            return (v == null || v.isBlank()) ? null : v;
        });
    }

    /** Opens a PrimeVue-like oxd select and picks an option by visible text. */
    protected void selectOption(String label, String optionText) {
        driver.element().click(selectByLabel(label));
        By option = By.xpath("//div[@role='listbox']//span[normalize-space()='" + optionText + "']");
        Waits.visible(driver, option);
        driver.element().click(option);
    }

    /** Opens a select and returns the visible option texts (without the '-- Select --' placeholder). */
    protected List<String> selectOptions(String label) {
        driver.element().click(selectByLabel(label));
        By options = By.xpath("//div[@role='listbox']//div[@role='option']//span");
        Waits.visible(driver, options);
        List<String> texts = driver.getDriver().findElements(options).stream()
                .map(WebElement::getText)
                .filter(t -> !t.isBlank() && !t.startsWith("-- Select"))
                .toList();
        return texts;
    }

    /** Types in an employee-name autocomplete and picks the suggestion containing {@code pick}. */
    protected void autocomplete(String label, String typed, String pick) {
        By input = inputByLabel(label);
        typeInto(input, typed);
        Waits.until(driver, d -> d.findElements(AutocompleteOption).stream()
                .anyMatch(o -> o.isDisplayed() && o.getText().contains(pick)));
        driver.getDriver().findElements(AutocompleteOption).stream()
                .filter(o -> o.getText().contains(pick))
                .findFirst()
                .orElseThrow()
                .click();
    }

    // ---------- feedback ----------
    /** Waits for a toast and returns its text, e.g. "Success Successfully Saved". */
    public String waitForToast() {
        if (isToastCaptureArmed()) {
            return Waits.until(driver, d -> takeCapturedToast());
        }
        Waits.visible(driver, Toast);
        return driver.getDriver().findElement(Toast).getText().replace("\n", " ").trim();
    }

    /**
     * Starts recording any toast that appears in the page. Call it right before the action that triggers
     * the toast: toasts disappear after a few seconds, and a slow click or redirect can outlast them.
     * {@link #waitForToast()} then returns the recorded text.
     */
    protected void armToastCapture() {
        ((org.openqa.selenium.JavascriptExecutor) driver.getDriver()).executeScript(
                // The text goes to sessionStorage because the app reloads the page after some saves,
                // which would wipe a plain JS variable.
                "sessionStorage.setItem('__toastArmed', '1'); sessionStorage.removeItem('__toastText');"
                        + "if (window.__toastObserver) { window.__toastObserver.disconnect(); }"
                        + "window.__toastObserver = new MutationObserver(function () {"
                        + "  var t = document.querySelector('.oxd-toast');"
                        + "  if (t && t.innerText && t.innerText.trim()) {"
                        + "    sessionStorage.setItem('__toastText', t.innerText.replace(/\\s+/g, ' ').trim()); } });"
                        + "window.__toastObserver.observe(document.body,"
                        + "  { childList: true, subtree: true, characterData: true });");
    }

    private boolean isToastCaptureArmed() {
        return Boolean.TRUE.equals(((org.openqa.selenium.JavascriptExecutor) driver.getDriver())
                .executeScript("return sessionStorage.getItem('__toastArmed') === '1';"));
    }

    /**
     * Returns the recorded toast text (and stops recording), or null if none was seen yet. After a page
     * reload the observer is gone, so a toast shown on the new page is picked up directly.
     */
    private String takeCapturedToast() {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver.getDriver();
        Object text = js.executeScript("var t = sessionStorage.getItem('__toastText');"
                + "if (!t) { var e = document.querySelector('.oxd-toast');"
                + "  if (e && e.innerText && e.innerText.trim()) { t = e.innerText.replace(/\\s+/g, ' ').trim(); } }"
                + "return t || null;");
        if (text == null) {
            return null;
        }
        js.executeScript("sessionStorage.removeItem('__toastText'); sessionStorage.removeItem('__toastArmed');"
                + "if (window.__toastObserver) { window.__toastObserver.disconnect(); window.__toastObserver = null; }");
        return text.toString();
    }

    public boolean isVisible(By locator) {
        return Waits.isVisible(driver, locator);
    }
}

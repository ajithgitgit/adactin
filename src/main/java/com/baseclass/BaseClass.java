package com.baseclass;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class BaseClass {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;
    protected JavascriptExecutor js;

    public BaseClass(WebDriver driver) {
    }

    // ==================================================
    // 01. BROWSER INITIALIZATION
    // ==================================================

    /**
     * Starts the requested browser and initializes shared Selenium helpers for a new test session.
     */
    public void launchBrowser(String browser) {
        if (browser == null || browser.trim().isEmpty()) {
            throw new IllegalArgumentException("Browser must not be empty");
        }
        if (driver != null) {
            throw new IllegalStateException("Quit the existing browser before launching another");
        }
        switch (browser.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "chrome":
                driver = new ChromeDriver();
                break;
            case "firefox":
                driver = new FirefoxDriver();
                break;
            case "edge":
                driver = new EdgeDriver();
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        actions = new Actions(driver);
        js = (JavascriptExecutor) driver;
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    // ==================================================
    // 02. BROWSER CONFIGURATION
    // ==================================================

    /**
     * Changes the timeout for subsequent explicit waits to accommodate slower pages.
     */
    public void setExplicitWait(long seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException("Wait must be positive");
        }
        wait = new WebDriverWait(driver, Duration.ofSeconds(seconds));
    }

    /**
     * Maximizes the browser to provide a larger viewport.
     */
    public void maximizeWindow() {
        driver.manage().window().maximize();
    }

    /**
     * Minimizes the browser window when testing window behavior.
     */
    public void minimizeWindow() {
        driver.manage().window().minimize();
    }

    /**
     * Enters fullscreen mode to test fullscreen layouts.
     */
    public void fullscreenWindow() {
        driver.manage().window().fullscreen();
    }

    /**
     * Sets browser window dimensions for responsive layout testing.
     */
    public void setWindowSize(int width, int height) {
        driver.manage().window().setSize(new Dimension(width, height));
    }

    // ==================================================
    // 03. BROWSER NAVIGATION
    // ==================================================

    /**
     * Loads a URL to establish the starting page of a test.
     */
    public void openUrl(String url) {
        driver.get(url);
    }

    /**
     * Navigates to a URL using the browser navigation API.
     */
    public void navigateTo(String url) {
        driver.navigate().to(url);
    }

    /**
     * Returns to the previous browser history entry to test back navigation.
     */
    public void navigateBack() {
        driver.navigate().back();
    }

    /**
     * Moves forward in browser history to test forward navigation.
     */
    public void navigateForward() {
        driver.navigate().forward();
    }

    /**
     * Reloads the current page to test persistence or refresh state.
     */
    public void refreshPage() {
        driver.navigate().refresh();
    }

    /**
     * Reads the current page title for navigation assertions.
     */
    public String getTitle() {
        return driver.getTitle();
    }

    /**
     * Reads the current URL to verify routing or redirects.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Retrieves page source for inspection or debugging.
     */
    public String getPageSource() {
        return driver.getPageSource();
    }

    // ==================================================
    // 04. LOCATOR AND ELEMENT IDENTIFICATION
    // ==================================================

    /**
     * Waits for an element to exist in the DOM, even if it is hidden.
     */
    public WebElement findElement(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Returns all currently matching elements; useful for lists and tables, including empty results.
     */
    public List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }

    /**
     * Counts currently matching elements for list or table assertions.
     */
    public int getElementCount(By locator) {
        return findElements(locator).size();
    }

    // ==================================================
    // 05. EXPLICIT WAITS
    // ==================================================

    /**
     * Waits for an element to be visible before reading or interacting with it.
     */
    public WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for an element to be visible and enabled before attempting a click.
     */
    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits for an element to disappear or become hidden, such as a loading spinner.
     */
    public boolean waitForInvisibility(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits for expected text to appear in an element after a dynamic update.
     */
    public boolean waitForText(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /**
     * Waits for the exact page title to confirm navigation has completed.
     */
    public boolean waitForTitle(String title) {
        return wait.until(ExpectedConditions.titleIs(title));
    }

    /**
     * Waits for the exact URL to confirm a redirect or navigation.
     */
    public boolean waitForUrl(String url) {
        return wait.until(ExpectedConditions.urlToBe(url));
    }

    // ==================================================
    // 06. WEBELEMENT OPERATIONS
    // ==================================================

    /**
     * Waits until an element is visible and enabled before clicking to reduce synchronization issues.
     */
    public void click(By locator) {
        waitForClickable(locator).click();
    }

    /**
     * Sends text or keyboard keys without clearing existing content.
     */
    public void sendKeys(By locator, CharSequence... value) {
        waitForVisibility(locator).sendKeys(value);
    }

    /**
     * Clears existing text before entering a new value in an input field.
     */
    public void type(By locator, String value) {
        WebElement e = waitForVisibility(locator);
        e.clear();
        e.sendKeys(value);
    }

    /**
     * Removes existing input text to reset a field.
     */
    public void clear(By locator) {
        waitForVisibility(locator).clear();
    }

    /**
     * Submits the form associated with an element when form submission is required.
     */
    public void submit(By locator) {
        waitForVisibility(locator).submit();
    }

    /**
     * Reads visible element text for assertions or data extraction.
     */
    public String getText(By locator) {
        return waitForVisibility(locator).getText();
    }

    // ==================================================
    // 07. ELEMENT PROPERTIES AND VALIDATION
    // ==================================================

    /**
     * Reads Selenium's combined attribute/property value for general element inspection.
     */
    public String getAttribute(By locator, String attribute) {
        return findElement(locator).getAttribute(attribute);
    }

    /**
     * Reads the DOM attribute specifically, rather than the corresponding live property.
     */
    public String getDomAttribute(By locator, String attribute) {
        return findElement(locator).getDomAttribute(attribute);
    }

    /**
     * Reads a live DOM property, such as the current input value.
     */
    public String getDomProperty(By locator, String property) {
        return findElement(locator).getDomProperty(property);
    }

    /**
     * Reads a computed CSS property to verify styling.
     */
    public String getCssValue(By locator, String property) {
        return findElement(locator).getCssValue(property);
    }

    /**
     * Identifies the HTML tag type of an element.
     */
    public String getTagName(By locator) {
        return findElement(locator).getTagName();
    }

    /**
     * Checks current visibility without an explicit wait; returns false for missing or stale elements.
     */
    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Checks whether a control is enabled before interaction.
     */
    public boolean isEnabled(By locator) {
        return findElement(locator).isEnabled();
    }

    /**
     * Checks selection state for checkboxes, radio buttons or options.
     */
    public boolean isSelected(By locator) {
        return findElement(locator).isSelected();
    }

    /**
     * Returns element position and dimensions for layout checks.
     */
    public Rectangle getElementRect(By locator) {
        return findElement(locator).getRect();
    }

    // ==================================================
    // 08. DROPDOWN HANDLING
    // ==================================================

    /**
     * Creates a reusable Select wrapper for a native HTML select element.
     */
    private Select dropdown(By locator) {
        return new Select(waitForVisibility(locator));
    }

    /**
     * Selects a native dropdown option using its displayed label.
     */
    public void selectByVisibleText(By locator, String text) {
        dropdown(locator).selectByVisibleText(text);
    }

    /**
     * Selects a native dropdown option using its value attribute.
     */
    public void selectByValue(By locator, String value) {
        dropdown(locator).selectByValue(value);
    }

    /**
     * Selects a native dropdown option using its zero-based index.
     */
    public void selectByIndex(By locator, int index) {
        dropdown(locator).selectByIndex(index);
    }

    /**
     * Reads the first selected option's text for validation.
     */
    public String getSelectedOption(By locator) {
        return dropdown(locator).getFirstSelectedOption().getText();
    }

    /**
     * Retrieves all native dropdown options to verify available choices.
     */
    public List<WebElement> getDropdownOptions(By locator) {
        return dropdown(locator).getOptions();
    }

    /**
     * Retrieves selected options, particularly useful for multi-select controls.
     */
    public List<WebElement> getAllSelectedOptions(By locator) {
        return dropdown(locator).getAllSelectedOptions();
    }

    /**
     * Clears all selections in a native multi-select dropdown.
     */
    public void deselectAll(By locator) {
        dropdown(locator).deselectAll();
    }

    /**
     * Deselects an option by value in a native multi-select dropdown.
     */
    public void deselectByValue(By locator, String value) {
        dropdown(locator).deselectByValue(value);
    }

    /**
     * Deselects an option by zero-based index in a native multi-select dropdown.
     */
    public void deselectByIndex(By locator, int index) {
        dropdown(locator).deselectByIndex(index);
    }

    /**
     * Deselects an option by displayed text in a native multi-select dropdown.
     */
    public void deselectByVisibleText(By locator, String text) {
        dropdown(locator).deselectByVisibleText(text);
    }

    // ==================================================
    // 09. CHECKBOX AND RADIO BUTTON HANDLING
    // ==================================================

    /**
     * Selects a checkbox only if it is not already selected.
     */
    public void checkCheckbox(By locator) {
        WebElement e = waitForClickable(locator);
        if (!e.isSelected()) e.click();
    }

    /**
     * Clears a checkbox only if it is currently selected.
     */
    public void uncheckCheckbox(By locator) {
        WebElement e = waitForClickable(locator);
        if (e.isSelected()) e.click();
    }

    /**
     * Selects a radio button without toggling an already selected control.
     */
    public void selectRadioButton(By locator) {
        checkCheckbox(locator);
    }

    // ==================================================
    // 10. MOUSE ACTIONS
    // ==================================================

    /**
     * Moves the pointer over an element to reveal hover menus or tooltips.
     */
    public void mouseHover(By locator) {
        actions.moveToElement(waitForVisibility(locator)).perform();
    }

    /**
     * Performs a double-click for controls that require two clicks.
     */
    public void doubleClick(By locator) {
        actions.doubleClick(waitForClickable(locator)).perform();
    }

    /**
     * Opens an element's context menu using a right-click.
     */
    public void rightClick(By locator) {
        actions.contextClick(waitForClickable(locator)).perform();
    }

    /**
     * Drags a source element onto a target to test drag-and-drop behavior.
     */
    public void dragAndDrop(By source, By target) {
        actions.dragAndDrop(waitForVisibility(source), waitForVisibility(target)).perform();
    }

    /**
     * Holds the mouse button down for interactions requiring a sustained press.
     */
    public void clickAndHold(By locator) {
        actions.clickAndHold(waitForVisibility(locator)).perform();
    }

    /**
     * Releases a previously held mouse button.
     */
    public void releaseMouse() {
        actions.release().perform();
    }

    // ==================================================
    // 11. KEYBOARD ACTIONS
    // ==================================================

    /**
     * Sends a keyboard key to the currently focused element.
     */
    public void pressKey(Keys key) {
        actions.sendKeys(key).perform();
    }

    /**
     * Sends Enter to a specified element to trigger keyboard-based actions.
     */
    public void pressEnter(By locator) {
        sendKeys(locator, Keys.ENTER);
    }

    /**
     * Selects text using Ctrl+A; macOS may require Command+A instead.
     */
    public void selectAllText(By locator) {
        sendKeys(locator, Keys.chord(Keys.CONTROL, "a"));
    }

    // ==================================================
    // 12. ALERT HANDLING
    // ==================================================

    /**
     * Waits for a JavaScript alert, confirmation or prompt to appear.
     */
    public Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    /**
     * Accepts a JavaScript dialog, equivalent to clicking OK.
     */
    public void acceptAlert() {
        waitForAlert().accept();
    }

    /**
     * Dismisses a JavaScript dialog, equivalent to clicking Cancel where available.
     */
    public void dismissAlert() {
        waitForAlert().dismiss();
    }

    /**
     * Reads JavaScript dialog text for validation.
     */
    public String getAlertText() {
        return waitForAlert().getText();
    }

    /**
     * Enters text into a JavaScript prompt dialog.
     */
    public void sendAlertText(String text) {
        waitForAlert().sendKeys(text);
    }

    // ==================================================
    // 13. FRAME HANDLING
    // ==================================================

    /**
     * Waits for a frame and switches into it using its zero-based index to access its contents.
     */
    public void switchToFrame(int index) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
    }

    /**
     * Waits for a frame and switches into it using its name or ID to access its contents.
     */
    public void switchToFrame(String nameOrId) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(nameOrId));
    }

    /**
     * Waits for a frame and switches into it using a locator to access its contents.
     */
    public void switchToFrame(By locator) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
    }

    /**
     * Returns to the top-level document after interacting with frames.
     */
    public void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    /**
     * Returns one level up from a nested frame.
     */
    public void switchToParentFrame() {
        driver.switchTo().parentFrame();
    }

    // ==================================================
    // 14. WINDOW AND TAB HANDLING
    // ==================================================

    /**
     * Returns the current window identifier so it can be restored later.
     */
    public String getWindowHandle() {
        return driver.getWindowHandle();
    }

    /**
     * Returns all open window identifiers for multi-window workflows.
     */
    public Set<String> getWindowHandles() {
        return driver.getWindowHandles();
    }

    /**
     * Changes WebDriver focus to a known window identifier.
     */
    public void switchToWindow(String windowId) {
        driver.switchTo().window(windowId);
    }

    /**
     * Waits for a window not in the previously captured handles and switches to it.
     */
    public void switchToNewWindow(Set<String> oldHandles) {
        String handle = wait.until(d -> {
            for (String h : d.getWindowHandles()) if (!oldHandles.contains(h)) return h;
            return null;
        });
        driver.switchTo().window(handle);
    }

    /**
     * Creates a new browser tab and switches focus to it.
     */
    public void openNewTab() {
        driver.switchTo().newWindow(WindowType.TAB);
    }

    /**
     * Creates a new browser window and switches focus to it.
     */
    public void openNewWindow() {
        driver.switchTo().newWindow(WindowType.WINDOW);
    }

    // ==================================================
    // 15. JAVASCRIPTEXECUTOR
    // ==================================================

    /**
     * Runs browser-side JavaScript for operations not covered by standard WebDriver methods.
     */
    public Object executeJavaScript(String script, Object... args) {
        return js.executeScript(script, args);
    }

    /**
     * Triggers a JavaScript click when appropriate; may bypass normal user interaction checks.
     */
    public void jsClick(By locator) {
        executeJavaScript("arguments[0].click();", waitForVisibility(locator));
    }

    /**
     * Adds a red outline for visual debugging; modifies the page style.
     */
    public void highlightElement(By locator) {
        executeJavaScript("arguments[0].style.outline='3px solid red';", findElement(locator));
    }

    // ==================================================
    // 16. SCROLLING OPERATIONS
    // ==================================================

    /**
     * Uses Selenium wheel actions to scroll by horizontal and vertical offsets.
     */
    public void scrollByActions(int x, int y) {
        actions.scrollByAmount(x, y).perform();
    }

    /**
     * Scrolls an element into the center of the viewport before inspection or interaction.
     */
    public void scrollIntoView(By locator) {
        executeJavaScript("arguments[0].scrollIntoView({block:'center'});", findElement(locator));
    }

    /**
     * Scrolls downward by the specified number of pixels.
     */
    public void scrollDown(int pixels) {
        executeJavaScript("window.scrollBy(0, arguments[0]);", pixels);
    }

    /**
     * Scrolls upward by the specified number of pixels.
     */
    public void scrollUp(int pixels) {
        executeJavaScript("window.scrollBy(0, -arguments[0]);", pixels);
    }

    /**
     * Scrolls to the current document bottom to inspect lower content.
     */
    public void scrollToBottom() {
        executeJavaScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    /**
     * Returns to the top of the document.
     */
    public void scrollToTop() {
        executeJavaScript("window.scrollTo(0, 0);");
    }

    // ==================================================
    // 17. SCREENSHOT HANDLING
    // ==================================================

    /**
     * Writes PNG bytes to a uniquely named file and returns its absolute path.
     */
    private String saveScreenshot(byte[] bytes, String fileName) throws IOException {
        Path directory = Paths.get("screenshots");
        Files.createDirectories(directory);
        String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path destination = directory.resolve(safeName + "_" + UUID.randomUUID() + ".png");
        Files.write(destination, bytes);
        return destination.toAbsolutePath().toString();
    }

    /**
     * Captures the browser viewport for failure evidence or debugging.
     */
    public String takeScreenshot(String fileName) throws IOException {
        return saveScreenshot(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES), fileName);
    }

    /**
     * Captures an individual visible element for visual evidence.
     */
    public String takeElementScreenshot(By locator, String fileName) throws IOException {
        return saveScreenshot(waitForVisibility(locator).getScreenshotAs(OutputType.BYTES), fileName);
    }

    // ==================================================
    // 18. COOKIE MANAGEMENT
    // ==================================================

    /**
     * Retrieves cookies visible to the current browsing context for inspection.
     */
    public Set<Cookie> getAllCookies() {
        return driver.manage().getCookies();
    }

    /**
     * Retrieves a named cookie for session or preference validation.
     */
    public Cookie getCookie(String name) {
        return driver.manage().getCookieNamed(name);
    }

    /**
     * Adds a cookie for the current domain to prepare browser state.
     */
    public void addCookie(String name, String value) {
        driver.manage().addCookie(new Cookie(name, value));
    }

    /**
     * Removes a named cookie to reset a specific preference or session value.
     */
    public void deleteCookie(String name) {
        driver.manage().deleteCookieNamed(name);
    }

    /**
     * Removes cookies for the current browsing context to reset cookie state.
     */
    public void deleteAllCookies() {
        driver.manage().deleteAllCookies();
    }

    // ==================================================
    // 19. FILE UPLOAD
    // ==================================================

    /**
     * Sends an absolute file path to a file input without using the native file chooser.
     */
    public void uploadFile(By locator, String filePath) {
        findElement(locator).sendKeys(Paths.get(filePath).toAbsolutePath().toString());
    }

    // ==================================================
    // 20. SHADOW DOM HANDLING
    // ==================================================

    /**
     * Obtains the shadow root of a host to access encapsulated elements.
     */
    public SearchContext getShadowRoot(By locator) {
        return findElement(locator).getShadowRoot();
    }

    /**
     * Waits for an element inside a shadow root, retrying transient missing or detached states.
     */
    public WebElement findShadowElement(By shadowHost, By shadowElement) {
        return wait.until(d -> {
            try {
                return d.findElement(shadowHost).getShadowRoot().findElement(shadowElement);
            } catch (NoSuchElementException | NoSuchShadowRootException | StaleElementReferenceException |
                     DetachedShadowRootException e) {
                return null;
            }
        });
    }

    // ==================================================
    // 21. BROWSER TEARDOWN
    // ==================================================

    /**
     * Closes only the current window or tab; use quitBrowser to end the entire session.
     */
    public void closeBrowser() {
        driver.close();
    }

    /**
     * Ends the WebDriver session and clears shared references to release resources.
     */
    public void quitBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
                wait = null;
                actions = null;
                js = null;
            }
        }
    }
}

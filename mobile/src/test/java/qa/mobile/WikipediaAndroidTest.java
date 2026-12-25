package qa.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public final class WikipediaAndroidTest {
    private static final String PACKAGE = "org.wikipedia";
    private static final String ARTICLE = "Moon";
    private static final String SECTION = "Names and etymology";
    private static final By HOME_SEARCH = id("search_text_view");
    private static final By SEARCH_CARD = id("search_card");
    private static final By SEARCH_TAB = By.xpath(
            "//*[@resource-id='org.wikipedia:id/main_nav_bar']//*[@text='Search']");
    private static final By SEARCH_INPUT = By.xpath(
            "//*[@resource-id='org.wikipedia:id/search_src_text' or @class='android.widget.EditText']");
    private static final By WIDGET_PROMPT_CLOSE = By.xpath(
            "//*[@resource-id='org.wikipedia:id/design_bottom_sheet']"
                    + "[.//*[@text='A Faster way to Search']]//*[@content-desc='Close']");
    private static final By ARTICLE_WEBVIEW = By.xpath(
            "//*[@resource-id='org.wikipedia:id/page_fragment']"
                    + "//*[@class='android.webkit.WebView' or @resource-id='org.wikipedia:id/page_web_view']");
    private static final By YEAR_IN_REVIEW_CLOSE = By.xpath(
            "//*[@content-desc='Explore your Wikipedia Year in Review']"
                    + "/following::*[@content-desc='Close']");
    private static final By EMPTY_SEARCH = By.xpath(
            "//*[@resource-id='org.wikipedia:id/fragment_search_results']"
                    + "//*[@class='android.widget.TextView' and @text='No results']");
    private static final By NEXT_ONBOARDING = By.xpath(
            "//*[@content-desc='Forward' or @content-desc='Next' or @text='Skip'"
                    + " or @text='Continue' or @text='Get started']");
    private AndroidDriver driver;

    @BeforeMethod
    public void openCleanApp() throws Exception {
        var options = new UiAutomator2Options()
                .setDeviceName("Android")
                .setAppPackage(PACKAGE)
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAppWaitActivity("org.wikipedia.*")
                .setNoReset(false)
                .setAutoGrantPermissions(true);
        String serial = System.getenv("ANDROID_SERIAL");
        if (serial != null && !serial.isBlank()) {
            options.setUdid(serial);
        }
        String apk = System.getenv("WIKIPEDIA_APK");
        if (apk != null && !apk.isBlank()) {
            Path apkPath = Path.of(apk).toAbsolutePath();
            if (!Files.isRegularFile(apkPath)) {
                throw new IllegalArgumentException("WIKIPEDIA_APK does not exist: " + apkPath);
            }
            options.setApp(apkPath.toString());
        }
        String server = System.getenv().getOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        driver = new AndroidDriver(URI.create(server).toURL(), options);
        for (int step = 0; step < 5; step++) {
            LocatedElement action = waitForAny(HOME_SEARCH, SEARCH_TAB, NEXT_ONBOARDING);
            if (!NEXT_ONBOARDING.equals(action.locator())) {
                return;
            }
            action.element().click();
        }
        waitForAny(HOME_SEARCH, SEARCH_TAB);
    }

    @Test
    public void searchOpensExactArticle() {
        openArticle(ARTICLE);
        assertTrue(waitFor(articleNode(ARTICLE)).isDisplayed(),
                "The article heading must match the search result exactly.");
    }

    @Test
    public void scrollRevealsSpecificArticleSection() {
        openArticle(ARTICLE);
        waitFor(articleNode(ARTICLE));
        By heading = articleNode(SECTION);
        assertFalse(isInsideViewport(heading),
                "The section must be below the initial article viewport to test scrolling.");
        for (int attempt = 0; attempt < 20 && !isInsideViewport(heading); attempt++) {
            Rectangle view = waitFor(ARTICLE_WEBVIEW).getRect();
            int x = view.getX() + view.getWidth() / 2;
            int start = view.getY() + view.getHeight() * 2 / 3;
            int end = view.getY() + view.getHeight() / 5;
            var finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            var swipe = new Sequence(finger, 0);
            var origin = PointerInput.Origin.viewport();
            swipe.addAction(finger.createPointerMove(Duration.ZERO, origin, x, start));
            swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            swipe.addAction(finger.createPointerMove(Duration.ofMillis(450), origin, x, end));
            swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            driver.perform(List.of(swipe));
        }
        assertTrue(isInsideViewport(heading), "Expected visible article section: " + SECTION);
    }

    @Test
    public void unknownSearchShowsExplicitEmptyState() {
        search("qzvwmjxtlpkhbnqszf");
        assertEquals(waitFor(EMPTY_SEARCH).getText(), "No results",
                "An unmatched query must show the empty results state, not an error or blank page.");
    }

    @AfterMethod(alwaysRun = true)
    public void quitAndCaptureFailure(ITestResult test) {
        if (driver == null) {
            return;
        }
        try {
            if (!test.isSuccess()) {
                saveEvidence(test.getMethod().getMethodName());
            }
        } finally {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    private void search(String query) {
        waitForAny(SEARCH_CARD, HOME_SEARCH, SEARCH_TAB).element().click();
        for (int step = 0; step < 3; step++) {
            LocatedElement screen = waitForAny(SEARCH_INPUT, WIDGET_PROMPT_CLOSE, SEARCH_CARD);
            if (SEARCH_INPUT.equals(screen.locator())) {
                break;
            }
            screen.element().click();
            if (SEARCH_CARD.equals(screen.locator())) {
                break;
            }
        }
        WebElement field = waitFor(SEARCH_INPUT);
        field.clear();
        field.sendKeys(query);
    }

    private void openArticle(String title) {
        search(title);
        By result = By.xpath("//*[@text='" + title + "' and not(@class='android.widget.EditText')"
                + " and not(@resource-id='org.wikipedia:id/search_src_text')]");
        waitFor(result).click();
        LocatedElement opened = waitForAny(ARTICLE_WEBVIEW, YEAR_IN_REVIEW_CLOSE);
        if (YEAR_IN_REVIEW_CLOSE.equals(opened.locator())) {
            opened.element().click();
            waitFor(ARTICLE_WEBVIEW);
        }
    }

    private static By articleNode(String text) {
        return By.xpath("//*[@resource-id='org.wikipedia:id/page_web_view'"
                + " or @class='android.webkit.WebView']"
                + "//*[@text='" + text + "' or @content-desc='" + text + "']");
    }

    private boolean isInsideViewport(By locator) {
        Optional<WebElement> candidate = visible(locator);
        if (candidate.isEmpty()) {
            return false;
        }
        try {
            Rectangle node = candidate.get().getRect();
            Rectangle view = waitFor(ARTICLE_WEBVIEW).getRect();
            return node.getHeight() > 0
                    && node.getY() >= view.getY()
                    && node.getY() < view.getY() + view.getHeight();
        } catch (StaleElementReferenceException ignored) {
            return false;
        }
    }

    private WebElement waitFor(By locator) {
        return waitForAny(locator).element();
    }

    private record LocatedElement(By locator, WebElement element) {}

    private LocatedElement waitForAny(By... locators) {
        return new WebDriverWait(driver, Duration.ofSeconds(35))
                .withMessage(() -> "No visible Wikipedia element: " + java.util.Arrays.toString(locators))
                .until(ignored -> {
                    for (By locator : locators) {
                        Optional<WebElement> match = visible(locator);
                        if (match.isPresent()) {
                            return new LocatedElement(locator, match.get());
                        }
                    }
                    return null;
                });
    }

    private Optional<WebElement> visible(By locator) {
        return driver.findElements(locator).stream().filter(element -> {
            try {
                return element.isDisplayed();
            } catch (StaleElementReferenceException ignored) {
                return false;
            }
        }).findFirst();
    }

    private static By id(String resource) {
        return AppiumBy.id(PACKAGE + ":id/" + resource);
    }

    private void saveEvidence(String testName) {
        try {
            Path evidence = Path.of("target", "mobile-evidence");
            Files.createDirectories(evidence);
            Files.write(evidence.resolve(testName + ".png"), driver.getScreenshotAs(OutputType.BYTES));
            Files.writeString(evidence.resolve(testName + ".xml"), driver.getPageSource());
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not capture Appium failure evidence: " + e.getMessage());
        }
    }
}

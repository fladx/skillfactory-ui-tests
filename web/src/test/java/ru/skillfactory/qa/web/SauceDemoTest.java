package ru.skillfactory.qa.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public final class SauceDemoTest {
    private static final String BACKPACK = "Sauce Labs Backpack";
    private WebDriver driver;
    private LoginPage login;

    @BeforeMethod
    public void openFreshBrowser() {
        var options = new ChromeOptions();
        options.addArguments("--window-size=1280,960", "--disable-features=PasswordLeakDetection");
        // SauceDemo uses a public test password; Chrome's password warning can cover app controls.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        var binary = System.getProperty("chrome.binary");
        if (binary != null && !binary.isBlank()) {
            options.setBinary(binary);
        }
        var proxy = System.getProperty("chrome.proxy");
        if (proxy != null && !proxy.isBlank()) {
            options.addArguments("--proxy-server=" + proxy);
        }
        // Enable only for a dedicated sandboxed CI/container environment that requires it.
        if (Boolean.getBoolean("chrome.noSandbox")) {
            options.addArguments("--no-sandbox");
        }
        options.addArguments("--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        login = new LoginPage(driver);
        login.open();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    @Test
    public void validCredentialsOpenProductCatalogue() {
        assertEquals(login.loginAsDemoUser().title(), "Products", "Expected the product catalogue");
    }

    @Test
    public void wrongPasswordDisplaysErrorWithoutOpeningCatalogue() {
        login.loginWithWrongPassword();
        assertEquals(login.error(),
                "Epic sadface: Username and password do not match any user in this service",
                "Expected the invalid-credentials error");
        assertFalse(driver.getCurrentUrl().contains("/inventory.html"),
                "Invalid credentials must not open the product catalogue");
    }

    @Test
    public void addingBackpackShowsOneMatchingItemInCart() {
        var inventory = login.loginAsDemoUser();
        inventory.addBackpack();
        assertEquals(inventory.cartCount(), "1", "The basket badge should show one item");
        var cart = inventory.openCart();
        assertEquals(cart.itemName(), BACKPACK, "Expected the selected product");
        assertEquals(cart.itemQuantity(), "1", "Expected a single unit of the product");
    }

    @Test
    public void sortingByPriceReordersAllProductsFromLowestToHighest() {
        var inventory = login.loginAsDemoUser();
        var original = inventory.prices();
        var expected = original.stream().sorted().toList();
        assertFalse(expected.equals(original), "The default order must differ from ascending price");
        inventory.sortByAscendingPrice();
        assertEquals(inventory.waitForPriceOrder(expected), expected,
                "All original prices should appear in ascending order");
    }
}

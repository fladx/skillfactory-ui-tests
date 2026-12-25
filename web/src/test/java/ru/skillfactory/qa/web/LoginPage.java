package ru.skillfactory.qa.web;

import org.openqa.selenium.WebDriver;

final class LoginPage extends Page {
    private static final String DEMO_URL = "https://www.saucedemo.com/";
    private static final String DEMO_USER = "standard_user";
    private static final String DEMO_PASSWORD = "secret_sauce"; // Public values displayed on SauceDemo.

    LoginPage(WebDriver driver) {
        super(driver);
    }

    void open() {
        driver.get(DEMO_URL);
    }

    InventoryPage loginAsDemoUser() {
        submit(DEMO_PASSWORD);
        return new InventoryPage(driver);
    }

    void loginWithWrongPassword() {
        submit("invalid-demo-password");
    }

    String error() {
        return text("error");
    }

    private void submit(String password) {
        type("username", DEMO_USER);
        type("password", password);
        click("login-button");
    }
}

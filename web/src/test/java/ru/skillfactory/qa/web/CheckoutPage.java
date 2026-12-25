package ru.skillfactory.qa.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

final class CheckoutPage extends Page {
    CheckoutPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.urlContains("/checkout-step-one.html"));
    }

    void enterDeliveryInformation() {
        type("firstName", "Demo");
        type("lastName", "Tester");
        type("postalCode", "12345");
        click("continue");
        wait.until(ExpectedConditions.urlContains("/checkout-step-two.html"));
    }

    String itemName() {
        return text("inventory-item-name");
    }

    void finish() {
        click("finish");
        wait.until(ExpectedConditions.urlContains("/checkout-complete.html"));
    }

    String confirmation() {
        return text("complete-header");
    }
}

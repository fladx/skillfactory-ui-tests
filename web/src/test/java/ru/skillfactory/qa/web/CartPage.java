package ru.skillfactory.qa.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

final class CartPage extends Page {
    CartPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.urlContains("/cart.html"));
    }

    String itemName() {
        return text("inventory-item-name");
    }

    String itemQuantity() {
        return text("item-quantity");
    }

    CheckoutPage checkout() {
        click("checkout");
        return new CheckoutPage(driver);
    }
}

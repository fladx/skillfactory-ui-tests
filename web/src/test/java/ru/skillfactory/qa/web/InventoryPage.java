package ru.skillfactory.qa.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

final class InventoryPage extends Page {
    InventoryPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.urlContains("/inventory.html"));
    }

    String title() {
        return text("title");
    }

    void addBackpack() {
        click("add-to-cart-sauce-labs-backpack");
    }

    String cartCount() {
        return text("shopping-cart-badge");
    }

    CartPage openCart() {
        click("shopping-cart-link");
        return new CartPage(driver);
    }
}

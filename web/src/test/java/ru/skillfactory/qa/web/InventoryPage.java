package ru.skillfactory.qa.web;

import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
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

    void sortByAscendingPrice() {
        new Select(wait.until(ExpectedConditions.elementToBeClickable(
                dataTest("product-sort-container")))).selectByValue("lohi");
    }

    List<BigDecimal> prices() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                dataTest("inventory-item-price"))).stream()
                .map(element -> new BigDecimal(element.getText().strip().replace("$", "")))
                .toList();
    }

    List<BigDecimal> waitForPriceOrder(List<BigDecimal> expected) {
        return wait.until(ignored -> {
            var actual = prices();
            return actual.equals(expected) ? actual : null;
        });
    }

    CartPage openCart() {
        click("shopping-cart-link");
        return new CartPage(driver);
    }
}

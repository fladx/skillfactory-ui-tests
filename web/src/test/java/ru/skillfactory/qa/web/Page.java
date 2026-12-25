package ru.skillfactory.qa.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

abstract class Page {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    Page(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    static By dataTest(String value) {
        return By.cssSelector("[data-test='" + value + "']");
    }

    void click(String field) {
        wait.until(ExpectedConditions.elementToBeClickable(dataTest(field))).click();
    }

    void type(String field, String value) {
        var input = wait.until(ExpectedConditions.visibilityOfElementLocated(dataTest(field)));
        input.clear();
        input.sendKeys(value);
    }

    String text(String field) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(dataTest(field))).getText();
    }

}

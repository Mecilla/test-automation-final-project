package com.testautomation.pages;

import org.openqa.selenium.*;
import java.math.BigDecimal;
import java.util.List;

public class CartPage extends BasePage {

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage awaitLoaded() {
        waitForUrl("cart.html");
        visible(testId("continue-shopping"));
        return this;
    }

    public List<String> productNames() {
        return driver.findElements(By.cssSelector(
                "[data-test='inventory-item-name'], .inventory_item_name"))
                .stream().map(WebElement::getText).toList();
    }

    public BigDecimal firstPrice() {
        return money(text(By.cssSelector(
                "[data-test='inventory-item-price'], .inventory_item_price")));
    }

    public void removeProduct() {
        click(By.cssSelector(
                "button[data-test^='remove'], button[id^='remove']"));
    }

    public boolean isEmpty() {
        return wait.until(d -> productNames().isEmpty());
    }

    public CheckoutPage checkout() {
        click(testId("checkout"));
        return new CheckoutPage(driver).awaitInformation();
    }
}

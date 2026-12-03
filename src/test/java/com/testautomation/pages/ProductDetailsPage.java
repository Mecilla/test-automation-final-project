package com.testautomation.pages;

import org.openqa.selenium.*;
import java.math.BigDecimal;

public class ProductDetailsPage extends BasePage {

    private static final By NAME = By.cssSelector(
            "[data-test='inventory-item-name'], .inventory_details_name");

    private static final By PRICE = By.cssSelector(
            "[data-test='inventory-item-price'], .inventory_details_price");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public ProductDetailsPage awaitLoaded() {
        waitForUrl("inventory-item");
        visible(NAME);
        return this;
    }

    public String name() {
        return text(NAME);
    }

    public BigDecimal price() {
        return money(text(PRICE));
    }

    public void addToCart() {
        click(By.cssSelector(
                "button[data-test^='add-to-cart'], button[id^='add-to-cart']"));
    }

    public CartPage openCart() {
        click(testId("shopping-cart-link"));
        return new CartPage(driver).awaitLoaded();
    }

    public ProductsPage backToProducts() {
        click(testId("back-to-products"));
        return new ProductsPage(driver).awaitLoaded();
    }
}

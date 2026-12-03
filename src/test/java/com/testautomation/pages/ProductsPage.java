package com.testautomation.pages;

import org.openqa.selenium.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductsPage extends BasePage {

    private static final By ITEM = By.cssSelector(
            "[data-test='inventory-item'], .inventory_item");

    private static final By NAME = By.cssSelector(
            "[data-test='inventory-item-name'], .inventory_item_name");

    private static final By PRICE = By.cssSelector(
            "[data-test='inventory-item-price'], .inventory_item_price");

    private static final By ADD = By.cssSelector(
            "button[data-test^='add-to-cart'], button[id^='add-to-cart']");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public ProductsPage awaitLoaded() {
        waitForUrl("inventory");
        visible(ITEM);
        return this;
    }

    public List<String> productNames() {
        visible(NAME);
        return driver.findElements(NAME).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .toList();
    }

    public String firstName() {
        return visible(ITEM).findElement(NAME).getText();
    }

    public BigDecimal firstPrice() {
        return money(visible(ITEM).findElement(PRICE).getText());
    }

    public ProductDetailsPage openFirstProduct() {
        visible(ITEM).findElement(NAME).click();
        return new ProductDetailsPage(driver).awaitLoaded();
    }

    public void addFirstProduct() {
        visible(ITEM).findElement(ADD).click();
    }

    public void removeFirstProduct() {
        visible(ITEM).findElement(By.cssSelector(
                "button[data-test^='remove'], button[id^='remove']")).click();
    }

    public int cartCount() {
        return Integer.parseInt(text(testId("shopping-cart-badge")));
    }

    public boolean cartIsEmpty() {
        return wait.until(d -> d.findElements(
                testId("shopping-cart-badge")).isEmpty());
    }

    public CartPage openCart() {
        click(testId("shopping-cart-link"));
        return new CartPage(driver).awaitLoaded();
    }

    public LoginPage logout() {
        click(By.id("react-burger-menu-btn"));
        click(By.id("logout_sidebar_link"));
        return new LoginPage(driver);
    }
}

package com.testautomation.pages;

import org.openqa.selenium.*;
import java.util.List;

public class CheckoutPage extends BasePage {

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage awaitInformation() {
        waitForUrl("checkout-step-one");
        visible(testId("firstName"));
        return this;
    }

    public void submitInformation(String firstName,
                                  String lastName,
                                  String postalCode) {
        type(testId("firstName"), firstName);
        type(testId("lastName"), lastName);
        type(testId("postalCode"), postalCode);
        click(testId("continue"));
    }

    public String errorMessage() {
        return text(testId("error"));
    }

    public List<String> reviewProducts() {
        waitForUrl("checkout-step-two");
        visible(testId("finish"));
        return driver.findElements(By.cssSelector(
                "[data-test='inventory-item-name'], .inventory_item_name"))
                .stream().map(WebElement::getText).toList();
    }

    public String finishOrder() {
        click(testId("finish"));
        waitForUrl("checkout-complete");
        return text(By.cssSelector(
                "[data-test='complete-header'], .complete-header"));
    }
}

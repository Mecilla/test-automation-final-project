package com.testautomation.pages;

import com.testautomation.config.UiConfig;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public static final String USER = "standard_user";
    public static final String PASSWORD = "secret_sauce";

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(UiConfig.baseUrl());
        visible(testId("username"));
        return this;
    }

    public void submit(String username, String password) {
        type(testId("username"), username);
        type(testId("password"), password);
        click(testId("login-button"));
    }

    public ProductsPage login() {
        submit(USER, PASSWORD);
        return new ProductsPage(driver).awaitLoaded();
    }

    public String errorMessage() {
        return text(testId("error"));
    }

    public boolean isDisplayed() {
        return visible(testId("login-button")).isDisplayed();
    }
}

package com.testautomation.tests;

import com.testautomation.config.UiConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.util.Locale;
import java.util.logging.Logger;

public abstract class BaseUiTest {

    protected WebDriver driver;

    private static final Logger LOGGER =
        Logger.getLogger(BaseUiTest.class.getName());

    @BeforeEach
    void openBrowser() {

        LOGGER.info("Starting browser: " + UiConfig.browser());

        switch (UiConfig.browser().toLowerCase(Locale.ROOT)) {

            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();

                if (UiConfig.headless()) {
                    options.addArguments("-headless");
                }

                driver = new FirefoxDriver(options);
            }

            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();

                if (UiConfig.headless()) {
                    options.addArguments("--headless=new");
                }

                driver = new ChromeDriver(options);
            }

            case "edge" -> {
                EdgeOptions options = new EdgeOptions();

                if (UiConfig.headless()) {
                    options.addArguments("--headless=new");
                }

                driver = new EdgeDriver(options);
            }

            default -> throw new IllegalArgumentException(
                "Unsupported browser: " + UiConfig.browser());
        }

        driver.manage().window()
            .setSize(new Dimension(1280, 900));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
            LOGGER.info("Browser closed");
        }
    }
}

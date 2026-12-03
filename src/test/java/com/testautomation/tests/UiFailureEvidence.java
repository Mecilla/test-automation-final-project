package com.testautomation.tests;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.*;
import org.openqa.selenium.*;

import java.io.ByteArrayInputStream;
import java.nio.file.*;
import java.util.UUID;
import java.util.logging.Logger;

public class UiFailureEvidence implements AfterTestExecutionCallback {

    private static final Logger LOGGER =
            Logger.getLogger(UiFailureEvidence.class.getName());

    @Override
    public void afterTestExecution(ExtensionContext context) {
        if (context.getExecutionException().isEmpty()) {
            return;
        }

        Object instance = context.getRequiredTestInstance();

        if (instance instanceof BaseUiTest test
                && test.driver instanceof TakesScreenshot screenshot) {

            try {
                byte[] image = screenshot.getScreenshotAs(OutputType.BYTES);

                Path folder = Path.of("build", "screenshots");
                Files.createDirectories(folder);

                Path file = folder.resolve(
                        context.getRequiredTestMethod().getName()
                        + "-" + UUID.randomUUID() + ".png");

                Files.write(file, image);

                Allure.attachment(
                        "Failure screenshot.png",
                        new ByteArrayInputStream(image));

                LOGGER.info("Failure screenshot saved: " + file);

            } catch (Exception exception) {
                LOGGER.warning("Could not capture screenshot: "
                        + exception.getMessage());
            }
        }
    }
}

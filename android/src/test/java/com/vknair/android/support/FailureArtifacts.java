package com.vknair.android.support;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * On a failure (or a failed attempt that will be retried), saves a screenshot and the
 * accessibility tree to build/reports/appium, so the cause can be seen without a rerun.
 */
public class FailureArtifacts implements ITestListener {

    private static final Path DIR = Path.of("build", "reports", "appium");

    @Override
    public void onTestFailure(ITestResult result) {
        save(result, "failed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (result.wasRetried()) {
            save(result, "retried");
        }
    }

    private static void save(ITestResult result, String outcome) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "."
                + result.getMethod().getMethodName() + "-" + result.getMethod().getCurrentInvocationCount()
                + "-" + outcome;
        try {
            Files.createDirectories(DIR);
            AndroidDriver driver = Driver.get();
            Files.write(DIR.resolve(name + ".png"), driver.getScreenshotAs(OutputType.BYTES));
            Files.writeString(DIR.resolve(name + ".xml"), driver.getPageSource(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save failure artifacts for " + name + ": " + e);
        }
    }
}

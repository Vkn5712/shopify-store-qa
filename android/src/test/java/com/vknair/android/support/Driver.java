package com.vknair.android.support;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.WebElement;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * One Appium session per test class; every test starts from a freshly reset app (data cleared,
 * so no cart or login carries over).
 */
public final class Driver {

    public static final String APP_ID = "com.saucelabs.mydemoapp.android";
    private static AndroidDriver driver;

    private Driver() {
    }

    public static AndroidDriver start() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setApp(Settings.get("appPath", "apps/mda.apk"))
                .setAppWaitActivity("*")
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Duration.ofSeconds(120))
                .setAdbExecTimeout(Duration.ofMinutes(1))
                .setUiautomator2ServerLaunchTimeout(Duration.ofMinutes(2))
                .setUiautomator2ServerInstallTimeout(Duration.ofMinutes(2))
                .amend("appium:disableWindowAnimation", true);
        String udid = Settings.get("udid", "");
        if (!udid.isBlank()) {
            options.setUdid(udid);
        }
        try {
            driver = new AndroidDriver(URI.create(Settings.get("appiumUrl", "http://127.0.0.1:4723")).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(e);
        }
        return driver;
    }

    /** Stops the app, wipes its data and opens it again on the catalog. */
    public static void resetApp() {
        driver.terminateApp(APP_ID);
        driver.executeScript("mobile: clearApp", Map.of("appId", APP_ID));
        driver.activateApp(APP_ID);
        dismissSystemDialogs();
    }

    /**
     * Taps "Wait" on Android's "... isn't responding" dialog if one is showing. On CI emulators the
     * launcher sometimes stalls during boot and the dialog covers the app under test.
     */
    public static void dismissSystemDialogs() {
        for (int i = 0; i < 3; i++) {
            List<WebElement> wait = driver.findElements(AppiumBy.id("android:id/aerr_wait"));
            if (wait.isEmpty()) {
                return;
            }
            System.out.println("Dismissing a system 'not responding' dialog");
            wait.getFirst().click();
        }
    }

    public static AndroidDriver get() {
        if (driver == null) {
            throw new IllegalStateException("no Appium session");
        }
        return driver;
    }

    public static void quit() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}

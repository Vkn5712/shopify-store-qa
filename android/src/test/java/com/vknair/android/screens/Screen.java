package com.vknair.android.screens;

import com.vknair.android.support.Driver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/** Shared helpers: ids, waits, scrolling, and reading prices like "$29.99". */
public abstract class Screen {

    protected final AndroidDriver driver = Driver.get();
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

    protected static By id(String name) {
        return AppiumBy.id(Driver.APP_ID + ":id/" + name);
    }

    protected static By description(String text) {
        return AppiumBy.accessibilityId(text);
    }

    protected WebElement visible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (org.openqa.selenium.TimeoutException e) {
            // A system dialog may have covered the app mid-test; clear it and look once more.
            Driver.dismissSystemDialogs();
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        }
    }

    protected void gone(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected List<WebElement> all(By locator) {
        return driver.findElements(locator);
    }

    protected boolean isShown(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElements(locator).getFirst().isDisplayed();
    }

    /** Scrolls the screen's scrollable view until an element with this resource id is on screen. */
    protected WebElement scrollToId(String name) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView("
                        + "new UiSelector().resourceId(\"" + Driver.APP_ID + ":id/" + name + "\"))"));
    }

    protected WebElement scrollToText(String text) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().text(\"" + text + "\"))"));
    }

    protected void type(String idName, String text) {
        WebElement field = scrollToId(idName);
        field.clear();
        field.sendKeys(text);
    }

    protected void hideKeyboard() {
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }

    public static BigDecimal money(String text) {
        return new BigDecimal(text.replaceAll("[^0-9.]", ""));
    }
}

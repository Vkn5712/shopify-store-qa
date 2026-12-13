package com.vknair.android.screens;

import io.appium.java_client.AppiumBy;

public class ShippingScreen extends Screen {

    public ShippingScreen() {
        visible(id("fullNameET"));
    }

    public ShippingScreen fill(String name, String address, String city, String state, String zip, String country) {
        type("fullNameET", name);
        type("address1ET", address);
        type("cityET", city);
        type("stateET", state);
        type("zipET", zip);
        type("countryET", country);
        hideKeyboard();
        return this;
    }

    public ShippingScreen submitExpectingErrors() {
        scrollToId("paymentBtn").click();
        return this;
    }

    public PaymentScreen toPayment() {
        scrollToId("paymentBtn").click();
        return new PaymentScreen();
    }

    public boolean errorShown(String text) {
        return !driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")")).isEmpty()
                && driver.findElement(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")")).isDisplayed();
    }
}

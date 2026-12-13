package com.vknair.android.screens;

public class ReviewScreen extends Screen {

    public ReviewScreen() {
        visible(io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().text(\"Place Order\")"));
    }

    public String completeMessage() {
        scrollToText("Place Order").click();
        return visible(id("completeTV")).getText();
    }
}

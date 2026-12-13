package com.vknair.android.screens;

public class PaymentScreen extends Screen {

    public PaymentScreen() {
        visible(id("cardNumberET"));
    }

    public ReviewScreen pay(String name, String card, String expiry, String securityCode) {
        type("nameET", name);
        type("cardNumberET", card);
        type("expirationDateET", expiry);
        type("securityCodeET", securityCode);
        hideKeyboard();
        scrollToText("Review Order").click();
        return new ReviewScreen();
    }
}

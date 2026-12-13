package com.vknair.android.screens;

public class LoginScreen extends Screen {

    public static final String USER = "bod@example.com";
    public static final String PASSWORD = "10203040";
    public static final String LOCKED_USER = "alice@example.com";

    public LoginScreen() {
        visible(id("loginBtn"));
    }

    public LoginScreen enter(String user, String password) {
        type("nameET", user);
        type("passwordET", password);
        hideKeyboard();
        return this;
    }

    public void submit() {
        scrollToId("loginBtn").click();
    }

    public String usernameError() {
        return visible(id("nameErrorTV")).getText();
    }

    public String passwordError() {
        return visible(id("passwordErrorTV")).getText();
    }
}

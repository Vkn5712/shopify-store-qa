package com.vknair.android.tests;

import com.vknair.android.screens.LoginScreen;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginTests extends BaseTest {

    @Test
    public void usernameIsRequired() {
        LoginScreen login = catalog().openLoginFromMenu();
        login.submit();
        assertThat(login.usernameError()).isEqualTo("Username is required");
    }

    @Test
    public void lockedOutUserIsToldWhy() {
        LoginScreen login = catalog().openLoginFromMenu();
        login.enter(LoginScreen.LOCKED_USER, LoginScreen.PASSWORD).submit();
        assertThat(login.passwordError()).isEqualTo("Sorry this user has been locked out.");
    }
}

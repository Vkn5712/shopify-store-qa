package com.vknair.android.tests;

import com.vknair.android.screens.CartScreen;
import com.vknair.android.screens.LoginScreen;
import com.vknair.android.screens.ShippingScreen;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckoutTests extends BaseTest {

    private ShippingScreen signInFromCart() {
        catalog().open("Sauce Labs Backpack").addToCart();
        CartScreen cart = new com.vknair.android.screens.ProductScreen().openCart();
        LoginScreen login = cart.checkoutSignedOut();
        login.enter(LoginScreen.USER, LoginScreen.PASSWORD).submit();
        return new ShippingScreen();
    }

    @Test
    public void checkoutAsksForSignInThenCompletes() {
        String message = signInFromCart()
                .fill("Vishnu Nair", "12 MG Road", "Noida", "Uttar Pradesh", "201301", "India")
                .toPayment()
                .pay("Vishnu Nair", "3258125675687891", "03/30", "123")
                .completeMessage();
        assertThat(message).isEqualTo("Checkout Complete");
    }

    @Test
    public void emptyShippingFormShowsEveryRequiredField() {
        ShippingScreen shipping = signInFromCart().submitExpectingErrors();
        assertThat(shipping.errorShown("Please provide your full name.")).isTrue();
        assertThat(shipping.errorShown("Please provide your address.")).isTrue();
        assertThat(shipping.errorShown("Please provide your city.")).isTrue();
    }
}

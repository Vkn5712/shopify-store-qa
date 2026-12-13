package com.vknair.android.tests;

import com.vknair.android.screens.CartScreen;
import com.vknair.android.screens.CatalogScreen;
import com.vknair.android.screens.ProductScreen;
import com.vknair.android.support.Driver;
import io.appium.java_client.appmanagement.ApplicationState;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The app opens a product by looking up its catalog position in a six-entry array (see FINDINGS.md),
 * so these tests use products at positions that do not crash: the black and orange backpacks.
 */
public class CartTests extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String ORANGE_BACKPACK = "Sauce Labs Backpack (orange)";

    @Test
    public void quantityOnTheProductPageGoesIntoTheCart() {
        ProductScreen product = catalog().open(BACKPACK);
        assertThat(product.quantity()).isEqualTo(1);
        product.increase().increase();
        assertThat(product.quantity()).isEqualTo(3);
        product.decrease();
        assertThat(product.quantity()).isEqualTo(2);
        product.addToCart();
        assertThat(product.cartBadge()).isEqualTo(2);
    }

    @Test
    public void quantityZeroDisablesAddToCart() {
        ProductScreen product = catalog().open(BACKPACK);
        product.decrease();
        assertThat(product.quantity()).isZero();
        assertThat(product.addToCartEnabled()).as("Add To Cart at quantity 0").isFalse();
        product.increase();
        assertThat(product.addToCartEnabled()).isTrue();
    }

    @Test
    public void cartTotalsAddUp() {
        ProductScreen black = catalog().open(BACKPACK);
        BigDecimal blackPrice = black.price();
        black.increase().addToCart();
        ProductScreen orange = black.backToCatalog().open(ORANGE_BACKPACK);
        BigDecimal orangePrice = orange.price();
        orange.addToCart();

        CartScreen cart = orange.openCart();
        assertThat(cart.itemCount()).isEqualTo(3);
        assertThat(cart.total()).as("2 x black backpack + 1 x orange backpack")
                .isEqualByComparingTo(blackPrice.multiply(BigDecimal.TWO).add(orangePrice));
        assertThat(cart.contains(BACKPACK)).isTrue();
        assertThat(cart.contains(ORANGE_BACKPACK)).isTrue();
    }

    @Test
    public void removingEveryLineEmptiesTheCart() {
        catalog().open(BACKPACK).addToCart();
        CartScreen cart = new ProductScreen().openCart();
        assertThat(cart.isEmpty()).isFalse();
        cart = cart.removeFirst();
        assertThat(cart.isEmpty()).isTrue();
    }

    @Test
    public void cartIsKeptWhenGoingBackToTheCatalogThroughTheMenu() {
        ProductScreen product = catalog().open(BACKPACK);
        product.addToCart();
        assertThat(product.backToCatalog().cartBadge()).as("cart badge on the catalog").isEqualTo(1);
    }

    @Test
    public void cartStillHasTheProductAfterAndroidBack() {
        ProductScreen product = catalog().open(BACKPACK);
        product.addToCart();
        CatalogScreen catalog = product.backWithAndroidBackButton();
        assertThat(catalog.openCart().contains(BACKPACK)).as("product in the cart after Back").isTrue();
    }

    /** Expected to fail while the defect exists; see FINDINGS.md. */
    @Test(expectedExceptions = AssertionError.class, description = "known defect: cart badge after Android Back")
    public void cartBadgeIsRightAfterAndroidBack() {
        ProductScreen product = catalog().open(BACKPACK);
        product.addToCart();
        CatalogScreen catalog = product.backWithAndroidBackButton();
        assertThat(catalog.cartBadge()).as("cart badge on the catalog after Back").isEqualTo(1);
    }

    /** Expected to fail while the defect exists: the cart is not saved when the app is closed. */
    @Test(expectedExceptions = AssertionError.class, description = "known defect: cart not saved")
    public void cartSurvivesTheAppBeingClosedAndReopened() {
        catalog().open(BACKPACK).addToCart();
        Driver.get().terminateApp(Driver.APP_ID);
        Driver.get().activateApp(Driver.APP_ID);
        assertThat(new CatalogScreen().cartBadge()).as("cart badge after reopening").isEqualTo(1);
    }

    /** Expected to fail while the defect exists: products after the sixth crash the app. */
    @Test(expectedExceptions = AssertionError.class, description = "known defect: crash on products after the sixth")
    public void openingTheBikeLightShowsItsPage() throws InterruptedException {
        catalog().tapProduct("Sauce Labs Bike Light");
        Thread.sleep(3_000);
        assertThat(Driver.get().queryAppState(Driver.APP_ID)).as("app state after tapping the product")
                .isEqualTo(ApplicationState.RUNNING_IN_FOREGROUND);
        assertThat(new ProductScreen().title()).isEqualTo("Sauce Labs Bike Light");
    }

    /** Expected to fail while the defect exists: the app's source plants a crash on the second product. */
    @Test(expectedExceptions = AssertionError.class, description = "known defect: crash on the second product")
    public void openingTheGreenBackpackShowsItsPage() throws InterruptedException {
        catalog().tapProduct("Sauce Labs Backpack (green)");
        Thread.sleep(3_000);
        assertThat(Driver.get().queryAppState(Driver.APP_ID)).as("app state after tapping the product")
                .isEqualTo(ApplicationState.RUNNING_IN_FOREGROUND);
        assertThat(new ProductScreen().title()).isEqualTo("Sauce Labs Backpack (green)");
    }
}

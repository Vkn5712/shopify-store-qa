package com.vknair.android.tests;

import com.vknair.android.screens.CartScreen;
import com.vknair.android.screens.CatalogScreen;
import com.vknair.android.screens.ProductScreen;
import com.vknair.android.support.Driver;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class CartTests extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    @Test
    public void quantityOnTheProductPageGoesIntoTheCart() {
        ProductScreen product = catalog().open(BACKPACK);
        assertThat(product.title()).isEqualTo(BACKPACK);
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

    /** BUG-005 (a bug the demo app plants on purpose): one Bolt T-Shirt goes into the cart as ten. */
    @Test(expectedExceptions = AssertionError.class, description = "BUG-005: known defect, see FINDINGS.md")
    public void addingOneBoltTShirtAddsOne() {
        catalog().open("Sauce Labs Bolt T-Shirt").addToCart();
        assertThat(new ProductScreen().cartBadge()).as("cart badge after adding 1").isEqualTo(1);
    }

    @Test
    public void cartTotalsAddUp() {
        ProductScreen backpack = catalog().open(BACKPACK);
        BigDecimal backpackPrice = backpack.price();
        backpack.increase().addToCart();
        ProductScreen light = backpack.backToCatalog().open(BIKE_LIGHT);
        BigDecimal lightPrice = light.price();
        light.addToCart();

        CartScreen cart = light.openCart();
        assertThat(cart.itemCount()).isEqualTo(3);
        assertThat(cart.total()).as("2 x backpack + 1 x bike light")
                .isEqualByComparingTo(backpackPrice.multiply(BigDecimal.TWO).add(lightPrice));
        assertThat(cart.contains(BACKPACK)).isTrue();
        assertThat(cart.contains(BIKE_LIGHT)).isTrue();
    }

    @Test
    public void removingEveryLineEmptiesTheCart() {
        catalog().open(BACKPACK).addToCart();
        CartScreen cart = new ProductScreen().openCart();
        assertThat(cart.isEmpty()).isFalse();
        cart = cart.removeFirst();
        assertThat(cart.isEmpty()).isTrue();
        assertThat(new CatalogScreenProbe().badge()).isZero();
    }

    /** BUG-006: the cart lives only in memory, so closing the app empties it. */
    @Test(expectedExceptions = AssertionError.class, description = "BUG-006: known defect, see FINDINGS.md")
    public void cartSurvivesTheAppBeingClosedAndReopened() {
        catalog().open(BACKPACK).addToCart();
        Driver.get().terminateApp(Driver.APP_ID);
        Driver.get().activateApp(Driver.APP_ID);
        assertThat(new CatalogScreen().cartBadge()).as("cart badge after reopening").isEqualTo(1);
    }

    @Test
    public void cartIsKeptWhenGoingBackToTheCatalogThroughTheMenu() {
        ProductScreen product = catalog().open(BACKPACK);
        product.addToCart();
        assertThat(product.cartBadge()).isEqualTo(1);
        assertThat(product.backToCatalog().cartBadge()).as("cart badge on the catalog").isEqualTo(1);
    }

    @Test
    public void backButtonFromAProductReturnsToTheCatalogAndKeepsTheCart() {
        ProductScreen product = catalog().open(BACKPACK);
        product.addToCart();
        CatalogScreen catalog = product.backWithAndroidBackButton();
        assertThat(catalog.visibleTitles()).isNotEmpty();
        assertThat(catalog.cartBadge()).isEqualTo(1);
    }

    /** The cart badge, read from whatever screen is showing. */
    private static final class CatalogScreenProbe extends com.vknair.android.screens.Screen {
        int badge() {
            return isShown(id("cartTV")) ? Integer.parseInt(driver.findElement(id("cartTV")).getText()) : 0;
        }
    }
}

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
    public void quantityCannotGoBelowOne() {
        ProductScreen product = catalog().open(BACKPACK);
        product.decrease();
        assertThat(product.quantity()).isEqualTo(1);
    }

    @Test
    public void cartTotalsAddUp() {
        ProductScreen backpack = catalog().open(BACKPACK);
        BigDecimal backpackPrice = backpack.price();
        backpack.increase().addToCart();
        ProductScreen light = backpack.back().open(BIKE_LIGHT);
        BigDecimal lightPrice = light.price();
        light.addToCart();

        CartScreen cart = light.openCart();
        assertThat(cart.lines()).extracting(CartScreen.Line::title).containsExactlyInAnyOrder(BACKPACK, BIKE_LIGHT);
        assertThat(cart.itemCount()).isEqualTo(3);
        BigDecimal expected = backpackPrice.multiply(BigDecimal.TWO).add(lightPrice);
        assertThat(cart.total()).isEqualByComparingTo(expected);
        assertThat(cart.lines().stream().map(CartScreen.Line::total).reduce(BigDecimal.ZERO, BigDecimal::add))
                .as("the lines add up to the total").isEqualByComparingTo(cart.total());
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

    @Test
    public void cartSurvivesTheAppBeingClosedAndReopened() {
        catalog().open(BACKPACK).addToCart();
        Driver.get().terminateApp(Driver.APP_ID);
        Driver.get().activateApp(Driver.APP_ID);
        assertThat(new CatalogScreen().cartBadge()).isEqualTo(1);
    }

    /** The cart badge, read from whatever screen is showing. */
    private static final class CatalogScreenProbe extends com.vknair.android.screens.Screen {
        int badge() {
            return isShown(id("cartTV")) ? Integer.parseInt(driver.findElement(id("cartTV")).getText()) : 0;
        }
    }
}

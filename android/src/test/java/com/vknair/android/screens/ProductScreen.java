package com.vknair.android.screens;

import java.math.BigDecimal;

public class ProductScreen extends Screen {

    // Wait for the title at the top: "Add To Cart" is below the fold on a phone, and Android
    // only reports views that are on screen until the page is scrolled.
    // The catalog has a "productTV" title too, so first wait for the catalog list to go away.
    // "Add To Cart" is below the fold on a phone, and Android only reports on-screen views.
    public ProductScreen() {
        gone(id("productRV"));
        visible(id("productTV"));
        visible(id("priceTV"));
    }

    public String title() {
        return visible(id("productTV")).getText();
    }

    public BigDecimal price() {
        return money(visible(id("priceTV")).getText());
    }

    public int quantity() {
        return Integer.parseInt(scrollToId("noTV").getText());
    }

    public ProductScreen increase() {
        scrollToId("plusIV").click();
        return this;
    }

    public ProductScreen decrease() {
        scrollToId("minusIV").click();
        return this;
    }

    public ProductScreen addToCart() {
        scrollToId("cartBt").click();
        return this;
    }

    /** Back to the catalog through the app's menu. */
    public CatalogScreen backWithAndroidBackButton() {
        driver.navigate().back();
        return new CatalogScreen();
    }

    public CatalogScreen backToCatalog() {
        visible(id("menuIV")).click();
        scrollToText("Catalog").click();
        return new CatalogScreen();
    }

    public boolean addToCartEnabled() {
        return scrollToId("cartBt").isEnabled();
    }

    public int cartBadge() {
        return isShown(id("cartTV")) ? Integer.parseInt(driver.findElement(id("cartTV")).getText()) : 0;
    }

    public CartScreen openCart() {
        visible(id("cartRL")).click();
        return new CartScreen();
    }
}

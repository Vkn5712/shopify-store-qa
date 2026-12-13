package com.vknair.android.screens;

import java.math.BigDecimal;

public class ProductScreen extends Screen {

    public ProductScreen() {
        visible(id("cartBt"));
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

    public CatalogScreen back() {
        driver.navigate().back();
        return new CatalogScreen();
    }

    public int cartBadge() {
        return isShown(id("cartTV")) ? Integer.parseInt(driver.findElement(id("cartTV")).getText()) : 0;
    }

    public CartScreen openCart() {
        visible(id("cartRL")).click();
        return new CartScreen();
    }
}

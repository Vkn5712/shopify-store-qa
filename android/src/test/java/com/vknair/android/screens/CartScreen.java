package com.vknair.android.screens;

import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartScreen extends Screen {

    public record Line(String title, BigDecimal price, int quantity) {
        public BigDecimal total() {
            return price.multiply(BigDecimal.valueOf(quantity));
        }
    }

    // A cart with items shows "My Cart"; an empty one shows "No Items" instead.
    public CartScreen() {
        visible(org.openqa.selenium.By.xpath("//*[@resource-id='" + com.vknair.android.support.Driver.APP_ID
                + ":id/productTV' or @resource-id='" + com.vknair.android.support.Driver.APP_ID + ":id/noItemTitleTV']"));
    }

    public boolean isEmpty() {
        return isShown(id("noItemTitleTV"));
    }

    public List<Line> lines() {
        List<Line> lines = new ArrayList<>();
        for (WebElement row : all(id("infoCL"))) {
            lines.add(new Line(
                    row.findElement(id("titleTV")).getText(),
                    money(row.findElement(id("priceTV")).getText()),
                    Integer.parseInt(row.findElement(id("noTV")).getText())));
        }
        return lines;
    }

    /** "3 items" at the bottom of the cart. */
    public int itemCount() {
        return Integer.parseInt(visible(id("itemsTV")).getText().replaceAll("\\D", ""));
    }

    /** True when a line with this product title is in the cart (scrolling to it if needed). */
    public boolean contains(String title) {
        try {
            return scrollToText(title).isDisplayed();
        } catch (org.openqa.selenium.NoSuchElementException e) {
            return false;
        }
    }

    /** True when a line with this product title is in the cart (scrolling to it if needed). */
    public boolean contains(String title) {
        try {
            return scrollToText(title).isDisplayed();
        } catch (org.openqa.selenium.NoSuchElementException e) {
            return false;
        }
    }

    public BigDecimal total() {
        return money(visible(id("totalPriceTV")).getText());
    }

    public CartScreen removeFirst() {
        visible(id("removeBt")).click();
        return new CartScreen();
    }

    public CartScreen increaseFirst() {
        visible(id("plusIV")).click();
        return this;
    }

    public LoginScreen checkoutSignedOut() {
        visible(id("cartBt")).click();
        return new LoginScreen();
    }

    public ShippingScreen checkoutSignedIn() {
        visible(id("cartBt")).click();
        return new ShippingScreen();
    }
}

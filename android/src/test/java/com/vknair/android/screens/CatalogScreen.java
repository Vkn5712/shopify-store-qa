package com.vknair.android.screens;

import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;

public class CatalogScreen extends Screen {

    public CatalogScreen() {
        visible(id("productRV"));
    }

    public List<String> visibleTitles() {
        return all(id("titleTV")).stream().map(WebElement::getText).toList();
    }

    public List<BigDecimal> visiblePrices() {
        return all(id("priceTV")).stream().map(e -> money(e.getText())).toList();
    }

    /** Sort options: priceAscCL, priceDesCL, nameAscCL, nameDesCL (ids in the sort dialog). */
    public CatalogScreen sortBy(String optionId) {
        visible(id("sortIV")).click();
        visible(id(optionId)).click();
        return new CatalogScreen();
    }

    /**
     * Opens a product by tapping its picture. The title text is not tappable, so: scroll the title
     * into view (it arrives from the bottom, with its picture above it on screen) and tap just above it.
     */
    public ProductScreen open(String productName) {
        org.openqa.selenium.Rectangle title = scrollToText(productName).getRect();
        int x = title.getX() + title.getWidth() / 2;
        int y = Math.max(title.getY() - 150, 1);
        driver.executeScript("mobile: clickGesture", java.util.Map.of("x", x, "y", y));
        return new ProductScreen();
    }

    /** The number on the cart icon; 0 when the badge is hidden. */
    public int cartBadge() {
        return isShown(id("cartTV")) ? Integer.parseInt(driver.findElement(id("cartTV")).getText()) : 0;
    }

    public CartScreen openCart() {
        visible(id("cartRL")).click();
        return new CartScreen();
    }

    public LoginScreen openLoginFromMenu() {
        visible(id("menuIV")).click();
        visible(description("Login Menu Item")).click();
        return new LoginScreen();
    }
}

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

    /** Taps the product's picture: the title text itself does not open the product. */
    public ProductScreen open(String productName) {
        scrollToText(productName);
        driver.findElement(io.appium.java_client.AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + productName + "\").fromParent(new UiSelector().resourceId(\""
                        + com.vknair.android.support.Driver.APP_ID + ":id/productIV\"))")).click();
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

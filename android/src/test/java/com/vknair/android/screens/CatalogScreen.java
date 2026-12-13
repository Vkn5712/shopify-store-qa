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
        tapProduct(productName);
        ProductScreen product = new ProductScreen();
        if (!product.title().equals(productName)) {
            throw new IllegalStateException("opened \"" + product.title() + "\" instead of \"" + productName + "\"");
        }
        return product;
    }

    /** Taps a product's picture without expecting anything in particular to happen. */
    public void tapProduct(String productName) {
        for (int attempt = 0; attempt < 3; attempt++) {
            org.openqa.selenium.Rectangle title = scrollToText(productName).getRect();
            WebElement picture = pictureAbove(title);
            if (picture != null) {
                picture.click();
                return;
            }
            // The picture is above the visible area: scroll up a little and look again.
            driver.executeScript("mobile: scrollGesture", java.util.Map.of(
                    "left", 100, "top", 600, "width", 800, "height", 800, "direction", "up", "percent", 0.3));
        }
        throw new IllegalStateException("could not find the picture of " + productName);
    }


    /** The product picture in the same column as this title, directly above it, if it is on screen. */
    private WebElement pictureAbove(org.openqa.selenium.Rectangle title) {
        int titleCenter = title.getX() + title.getWidth() / 2;
        WebElement best = null;
        int bestGap = Integer.MAX_VALUE;
        for (WebElement picture : all(id("productIV"))) {
            org.openqa.selenium.Rectangle r = picture.getRect();
            int gap = title.getY() - (r.getY() + r.getHeight());
            boolean sameColumn = Math.abs(r.getX() + r.getWidth() / 2 - titleCenter) < r.getWidth() / 2;
            if (sameColumn && gap >= -5 && gap < bestGap && r.getHeight() > 100) {
                best = picture;
                bestGap = gap;
            }
        }
        return best;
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

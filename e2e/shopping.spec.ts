import { expect, test } from "@playwright/test";

import { amountIn, cartDrawer, cartLink, chooseVariant, lineConfirmed, priceOnPage, storefront, subtotal, variants } from "./storefront";

test.describe("browsing", () => {
  test("home page shows the featured collection and recommended products", async ({ page }) => {
    await page.goto("/");
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
    const recommended = page.getByRole("region", { name: "Recommended Products" });
    await expect(recommended.locator(".product-item").first()).toBeVisible();
  });

  test("a collection lists its products and leads to a product page", async ({ page }) => {
    const { collection } = await storefront<{ collection: { title: string; products: { nodes: { title: string }[] } } }>(
      `{ collection(handle: "shoes") { title products(first: 50) { nodes { title } } } }`);
    await page.goto("/collections/shoes");
    await expect(page.getByRole("heading", { level: 1, name: collection.title })).toBeVisible();
    await expect(page.locator(".product-item")).toHaveCount(collection.products.nodes.length);
    const first = collection.products.nodes[0]!.title;
    await page.locator(".product-item", { hasText: first }).first().click();
    await expect(page.getByRole("heading", { level: 1, name: first })).toBeVisible();
  });

  test("search finds every matching product", async ({ page }) => {
    const { search } = await storefront<{ search: { totalCount: number } }>(`{ search(query: "hoodie", first: 50, types: PRODUCT) { totalCount } }`);
    await page.goto("/search?q=hoodie");
    const results = page.locator(".search-result").filter({ has: page.getByRole("heading", { name: "Products" }) });
    await expect(results.locator(".search-results-item")).toHaveCount(search.totalCount);
  });

  test("an unknown product is a 404 page, not a crash", async ({ page }) => {
    const response = await page.goto("/products/no-such-product-xyz");
    expect(response?.status()).toBe(404);
    await expect(page.getByRole("heading", { name: "Oops" })).toBeVisible();
  });
});

test.describe("product page", () => {
  test("choosing a variant updates the URL and the price", async ({ page }) => {
    const all = (await variants("sweatpants")).filter((v) => v.availableForSale);
    const cheap = all.reduce((a, b) => (Number(a.price.amount) <= Number(b.price.amount) ? a : b));
    const dear = all.reduce((a, b) => (Number(a.price.amount) >= Number(b.price.amount) ? a : b));
    expect(Number(dear.price.amount), "test data: sweatpants prices should differ by variant").toBeGreaterThan(Number(cheap.price.amount));

    await page.goto("/products/sweatpants");
    await chooseVariant(page, dear);
    await expect.poll(async () => amountIn(await priceOnPage(page).textContent())).toBe(Number(dear.price.amount));
    await chooseVariant(page, cheap);
    await expect.poll(async () => amountIn(await priceOnPage(page).textContent())).toBe(Number(cheap.price.amount));
  });

  test("a sold-out product cannot be added to the cart", async ({ page }) => {
    await page.goto("/products/leggings");
    const button = page.getByRole("button", { name: "Sold out" });
    await expect(button).toBeVisible();
    await expect(button).toBeDisabled();
    await expect(page.getByRole("button", { name: "Add to cart" })).toHaveCount(0);
  });
});

test.describe("cart", () => {
  test("add, change quantity, remove: totals follow", async ({ page }) => {
    const v = (await variants("workout-shirt")).find((x) => x.availableForSale)!;
    const unit = Number(v.price.amount);
    await page.goto("/products/workout-shirt");
    await chooseVariant(page, v);
    await page.getByRole("button", { name: "Add to cart" }).click();

    const drawer = cartDrawer(page);
    await expect(drawer).toBeVisible();
    await lineConfirmed(page);
    await expect(drawer.getByText("Quantity: 1")).toBeVisible();
    await expect.poll(() => subtotal(page)).toBe(unit);
    await expect(cartLink(page)).toContainText("1");

    await drawer.getByRole("button", { name: "Increase quantity" }).click();
    await expect(drawer.getByText("Quantity: 2")).toBeVisible();
    await lineConfirmed(page);
    await expect.poll(() => subtotal(page)).toBe(2 * unit);
    await expect(drawer.getByRole("button", { name: "Decrease quantity" })).toBeEnabled();

    await drawer.getByRole("button", { name: "Decrease quantity" }).click();
    await expect(drawer.getByText("Quantity: 1")).toBeVisible();
    await lineConfirmed(page);
    await expect(drawer.getByRole("button", { name: "Decrease quantity" })).toBeDisabled();   // cannot go to 0 this way

    await drawer.getByRole("button", { name: "Remove" }).click();
    await expect(drawer.getByText(/haven.t added anything yet/)).toBeVisible();
    await expect(cartLink(page)).toContainText("0");
  });

  test("the cart survives a reload and offers checkout", async ({ page }) => {
    await page.goto("/products/black-sunnies");               // single-variant product: no options to pick
    await page.getByRole("button", { name: "Add to cart" }).click();
    await lineConfirmed(page);

    await page.goto("/cart");
    // The /cart page renders its own cart and still has the (hidden) drawer: use the page's.
    const cartPage = page.getByRole("region", { name: "Cart page" });
    await expect(cartPage.locator(".cart-line")).toHaveCount(1);
    const checkout = cartPage.getByRole("link", { name: /Continue to Checkout/ });
    await expect(checkout).toHaveAttribute("href", /^https:\/\/.+\/checkout/);
  });

  test("two different products give two lines and the right subtotal", async ({ page }) => {
    const a = (await variants("black-sunnies"))[0]!;
    const b = (await variants("beanie")).find((x) => x.availableForSale)!;
    await page.goto("/products/black-sunnies");
    await page.getByRole("button", { name: "Add to cart" }).click();
    await lineConfirmed(page);
    await page.goto("/products/beanie");
    await chooseVariant(page, b);
    await page.getByRole("button", { name: "Add to cart" }).click();
    await lineConfirmed(page, 2);
    await expect.poll(() => subtotal(page)).toBe(Number(a.price.amount) + Number(b.price.amount));
  });
});

test.describe("phone layout", () => {
  test("the menu button opens the navigation", async ({ page, isMobile }) => {
    test.skip(!isMobile, "the menu button only shows on small screens");
    await page.goto("/");
    await page.locator(".header-menu-mobile-toggle").click();
    const menu = page.getByRole("dialog", { name: "MENU" });
    await expect(menu).toBeVisible();
    await expect(menu.getByRole("link").first()).toBeVisible();
  });
});

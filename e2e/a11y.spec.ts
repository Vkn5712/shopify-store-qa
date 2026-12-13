/**
 * Accessibility: axe-core scans of the main pages, compared against a baseline of known issues
 * (e2e/a11y-baseline.json). A new kind of violation fails the run; known ones are reported and
 * tracked in FINDINGS.md. Plus checks for problems axe cannot see.
 */
import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
import * as fs from "node:fs";
import * as path from "node:path";

import { cartDrawer, chooseVariant, variants } from "./storefront";

const BASELINE: Record<string, string[]> = JSON.parse(fs.readFileSync(path.join(__dirname, "a11y-baseline.json"), "utf8"));

async function scan(page: Page, name: string) {
  const results = await new AxeBuilder({ page }).withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa"]).analyze();
  const found = results.violations.map((v) => ({ rule: v.id, impact: v.impact, help: v.help, nodes: v.nodes.length, targets: v.nodes.slice(0, 3).map((n) => n.target.join(" ")) }));
  await test.info().attach(`axe-${name}.json`, { body: JSON.stringify(found, null, 2), contentType: "application/json" });
  const known = BASELINE[name] ?? [];
  const fresh = found.filter((v) => !known.includes(v.rule));
  for (const v of found) console.log(`[${name}] ${known.includes(v.rule) ? "known" : "NEW  "} ${v.rule} (${v.impact}, ${v.nodes} nodes): ${v.help}`);
  expect(fresh, `new accessibility violations on ${name}`).toEqual([]);
}

test("home page", async ({ page }) => {
  await page.goto("/");
  await scan(page, "home");
});

test("collection page", async ({ page }) => {
  await page.goto("/collections/featured");
  await scan(page, "collection");
});

test("product page", async ({ page }) => {
  await page.goto("/products/sweatpants");
  await scan(page, "product");
});

test("cart drawer with an item", async ({ page }) => {
  await page.goto("/products/black-sunnies");
  await page.getByRole("button", { name: "Add to cart" }).click();
  await expect(cartDrawer(page).locator(".cart-line")).toHaveCount(1);
  await scan(page, "cart");
});

test("search results", async ({ page }) => {
  await page.goto("/search?q=hoodie");
  await scan(page, "search");
});

// What axe cannot judge. These describe how the page should behave; the ones marked test.fail
// are known defects (FINDINGS.md). If one starts passing, Playwright reports it, so the finding
// gets closed instead of going stale.
test("BUG-001: the selected size and colour are announced to screen readers", async ({ page }) => {
  test.fail(true, "BUG-001: option buttons show the selection only with a CSS border");
  const v = (await variants("sweatpants")).find((x) => x.availableForSale)!;
  await page.goto("/products/sweatpants");
  await chooseVariant(page, v);
  const size = v.selectedOptions.find((o) => o.name === "Size")!.value;
  const button = page.locator(".product-options").filter({ has: page.getByRole("heading", { name: "Size" }) })
    .getByRole("button", { name: size, exact: true });
  await expect(button).toHaveAttribute("aria-pressed", "true", { timeout: 2_000 });
});

test("BUG-002: the phone menu button has a name that says what it does", async ({ page }) => {
  test.fail(true, "BUG-002: the button's only content is the ☰ symbol inside a heading");
  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto("/");
  await expect(page.locator(".header-menu-mobile-toggle")).toHaveAccessibleName(/menu/i, { timeout: 2_000 });
});

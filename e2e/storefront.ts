/**
 * Test data straight from the Storefront API the store itself uses, so expectations follow the
 * catalogue instead of hard-coding prices that could change.
 */
import { expect, type Page } from "@playwright/test";

const API = process.env.STOREFRONT_API ?? "https://mock.shop/api";

export async function storefront<T>(query: string, variables: Record<string, unknown> = {}): Promise<T> {
  const res = await fetch(API, { method: "POST", headers: { "content-type": "application/json" }, body: JSON.stringify({ query, variables }) });
  const body = await res.json();
  if (body.errors) throw new Error(JSON.stringify(body.errors));
  return body.data as T;
}

export type Variant = { id: string; availableForSale: boolean; price: { amount: string }; selectedOptions: { name: string; value: string }[] };

export async function variants(handle: string): Promise<Variant[]> {
  const data = await storefront<{ product: { variants: { nodes: Variant[] } } }>(
    `query($h: String!) { product(handle: $h) { variants(first: 100) { nodes { id availableForSale price { amount } selectedOptions { name value } } } } }`,
    { h: handle });
  return data.product.variants.nodes;
}

/** The number in a formatted price such as "$42.00" or "CA$42.00". */
export function amountIn(text: string | null): number {
  const m = (text ?? "").replace(/,/g, "").match(/\d+(\.\d+)?/);
  if (!m) throw new Error(`no amount in "${text}"`);
  return Number(m[0]);
}

export const priceOnPage = (page: Page) => page.getByRole("group", { name: "Price" }).first();
export const cartDrawer = (page: Page) => page.getByRole("dialog", { name: "CART" });
export const cartLink = (page: Page) => page.getByRole("link", { name: /^Cart/ });

/** Picks each option of a variant by clicking its button, as a shopper would. */
export async function chooseVariant(page: Page, variant: Variant) {
  for (const { name, value } of variant.selectedOptions) {
    const group = page.locator(".product-options").filter({ has: page.getByRole("heading", { name, exact: true }) });
    await group.getByRole("button", { name: value, exact: true }).click();
    await expect(page).toHaveURL(new RegExp(`${encodeURIComponent(name)}=${encodeURIComponent(value).replace(/%20/g, "(\\+|%20)")}`));
  }
}

/** The cart subtotal, or NaN while it still shows "-" (the cart has not been confirmed yet). */
export async function subtotal(page: Page): Promise<number> {
  const text = await cartDrawer(page).locator(".cart-subtotal dd").textContent();
  return /\d/.test(text ?? "") ? amountIn(text) : NaN;
}

/**
 * Hydrogen shows a new cart line straight away (optimistic UI) and disables its buttons until
 * Shopify confirms it. Navigating away before then loses the add, so wait for the confirmation.
 */
export async function lineConfirmed(page: Page, count = 1) {
  const lines = cartDrawer(page).locator(".cart-line");
  await expect(lines).toHaveCount(count);
  for (let i = 0; i < count; i++) {
    await expect(lines.nth(i).getByRole("button", { name: "Remove" })).toBeEnabled();
  }
}

import { defineConfig, devices } from "@playwright/test";

// The store under test: Shopify's Hydrogen starter (store/, cloned by scripts/setup-store.sh),
// served by Hydrogen's production preview server against mock.shop.
const BASE_URL = process.env.STORE_URL ?? "http://localhost:3000";

export default defineConfig({
  testDir: "e2e",
  timeout: 45_000,
  expect: { timeout: 10_000 },
  retries: process.env.CI ? 1 : 0,
  fullyParallel: true,
  reporter: [["list"], ["html", { open: "never" }], ["junit", { outputFile: "reports/e2e/junit.xml" }]],
  use: { baseURL: BASE_URL, trace: "retain-on-failure", screenshot: "only-on-failure" },
  webServer: process.env.STORE_URL ? undefined : {
    // Shopify CLI must run from inside the Hydrogen project.
    command: "cd store && npm run preview -- --port 3000",
    url: BASE_URL,
    timeout: 240_000,
    reuseExistingServer: !process.env.CI,
    env: { SHOPIFY_CLI_NO_ANALYTICS: "1" },
  },
  projects: [
    { name: "chromium", use: { ...devices["Desktop Chrome"] }, testIgnore: /a11y/ },
    { name: "firefox", use: { ...devices["Desktop Firefox"] }, testIgnore: /a11y/ },
    { name: "webkit", use: { ...devices["Desktop Safari"] }, testIgnore: /a11y/ },
    // Most Shopify traffic is phones.
    { name: "mobile-android", use: { ...devices["Pixel 7"] }, testIgnore: /a11y/ },
    { name: "mobile-ios", use: { ...devices["iPhone 15"] }, testIgnore: /a11y/ },
    { name: "accessibility", use: { ...devices["Desktop Chrome"] }, testMatch: /a11y/ },
  ],
});

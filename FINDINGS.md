# Findings

Defects found in the system under test, and the places where the test environment behaves
differently from a real Shopify store. Every item is backed by a test that fails, or is marked as
an expected failure, until it is fixed; nothing here is from reading code alone.

Store under test: Shopify `mock-shop-starter` at commit `bb4dfb4`. Evidence: CI run artifacts
(`e2e-accessibility`, `api-report`).

## Defects

### BUG-001: The selected size and colour are not announced to screen readers

| | |
|---|---|
| Severity / priority | High / High (a blind shopper cannot tell which size they are buying) |
| Where | Product page, option buttons (`app/components/ProductForm.tsx`) |
| WCAG | 4.1.2 Name, Role, Value (A) |
| Test | `e2e/a11y.spec.ts` "BUG-001" (marked `test.fail` until fixed) |

**Steps:** open `/products/sweatpants`, choose Size "Small" and any colour; inspect the Size buttons
with a screen reader or the accessibility tree.

**Expected:** the chosen button reports it is selected (`aria-pressed="true"`, or radio buttons with
`aria-checked`).
**Actual:** `<button type="button" class="product-options-item">Small</button>`: no state at all. The
selection is shown only by a 1 px black border (inline style), which a screen reader cannot see.

**Suggested fix:** add `aria-pressed={selected}` to the option buttons (or render each option group
as a radio group).

### BUG-002: The phone menu button is named "☰"

| | |
|---|---|
| Severity / priority | Medium / Medium |
| Where | Header on small screens (`HeaderMenuMobileToggle` in `app/components/Header.tsx`) |
| WCAG | 4.1.2 Name, Role, Value; 2.4.6 Headings and Labels |
| Test | `e2e/a11y.spec.ts` "BUG-002" (marked `test.fail`) |

**Steps:** open the store at 390 px wide; read the menu button's accessible name.
**Expected:** "Open menu" or similar. **Actual:** "☰", which screen readers read as a symbol name
("trigram for heaven") or skip. The button also wraps the symbol in an `<h3>`, putting a meaningless
heading in the page outline. axe does not flag it because the name is not empty.

**Suggested fix:** `<button aria-label="Open menu">☰</button>`, without the heading.

### BUG-003: The cart drawer has a button with no name

| | |
|---|---|
| Severity / priority | Medium / High (axe rates it critical) |
| Where | Every drawer (cart, search, menu): `<button className="close-outside" />` in `app/components/Aside.tsx` |
| WCAG | 4.1.2 (axe rule `button-name`) |
| Test | `e2e/a11y.spec.ts` "cart drawer with an item" (in the baseline, so a new issue still fails the run) |

**Steps:** add any product to the cart so the drawer opens; run axe, or tab through the drawer.
**Expected:** every button has a name. **Actual:** an empty button (it closes the drawer when the
dimmed page is clicked) is announced as just "button" to screen-reader and keyboard users.

**Suggested fix:** `aria-hidden="true"` and `tabIndex={-1}` on the overlay button (the drawer already
has a labelled Close button), or give it `aria-label="Close cart"`.

### BUG-004: The cart subtotal breaks its list semantics

| | |
|---|---|
| Severity / priority | Low / Low (axe rates it serious) |
| Where | `<dl role="group" className="cart-subtotal">` in `app/components/CartSummary.tsx` |
| Test | as BUG-003 (axe rule `dlitem`, 2 elements) |

`role="group"` replaces the definition list's own role, so the `Subtotal` term and its amount are no
longer read as a pair. **Fix:** remove `role="group"`.

### BUG-005: Opening the second product crashes the app (Android)

| | |
|---|---|
| Severity / priority | Critical / High |
| Where | Sauce Labs My Demo App 2.3.0, catalog: "Sauce Labs Backpack (green)" |
| Test | `CartTests.openingTheGreenBackpackShowsItsPage` (expects the failure until fixed) |
| Evidence | device log: `java.lang.NullPointerException: Attempt to invoke virtual method 'int java.lang.Integer.intValue()' on a null object reference` |

**Steps:** open the app, tap the second product in the catalog. **Expected:** its product page.
**Actual:** the app crashes. The catalog maps each position through an array whose second entry is
`null`; the app's source says this one is "an intentionally introduced bug for demos".

### BUG-006: Opening any product after the sixth crashes the app (Android)

| | |
|---|---|
| Severity / priority | Critical / Highest (most of the catalog cannot be bought) |
| Where | My Demo App 2.3.0, `ProductCatalogFragment.java:156` |
| Test | `CartTests.openingTheBikeLightShowsItsPage` (expects the failure) |
| Evidence | device log: `java.lang.ArrayIndexOutOfBoundsException: length=6; index=6` (index 7 for the next product) |

**Steps:** tap "Sauce Labs Bike Light", or any product from the seventh on. **Expected:** its product
page. **Actual:** the app crashes. The same six-entry array is indexed with the catalog position,
so every position from 6 up is out of range. Found by the tests first (the app vanished to the
Android home screen), then read in the device log the job now saves on every run.

### BUG-007: The cart badge is wrong after Android's Back button (Android)

| | |
|---|---|
| Severity / priority | Medium / Medium |
| Where | My Demo App 2.3.0, catalog header after returning from a product page |
| Tests | `CartTests.cartBadgeIsRightAfterAndroidBack` (expects the failure) and `cartStillHasTheProductAfterAndroidBack` (passes) |

**Steps:** open the black backpack, Add To Cart, press Android's Back button. **Expected:** the catalog
with a cart badge of 1. **Actual:** no badge, although opening the cart shows the backpack is still
in it. A product page opens as a new copy of the main screen on top of the catalog
(`ST.startMainActivity`), so Back returns to the old catalog screen, whose badge was never
refreshed. Returning through the app's own menu shows the right badge
(`cartIsKeptWhenGoingBackToTheCatalogThroughTheMenu`).

### BUG-008: Closing the app empties the cart (Android)

| | |
|---|---|
| Severity / priority | Medium / Medium (shoppers lose their cart when Android closes the app in the background) |
| Where | My Demo App 2.3.0: the cart is a static in-memory list (`ST.cartItemList`) |
| Test | `CartTests.cartSurvivesTheAppBeingClosedAndReopened` (expects the failure) |

**Steps:** add a product; force-close the app; open it again. **Expected:** the cart still holds the
product. **Actual:** the cart is empty. Products are kept in a database; the cart is not.

**A note on the demo app:** it is built for test practice and its source plants some bugs on purpose.
BUG-005 is one of them. BUG-006 to BUG-008 are not marked as deliberate in the source; either way,
each was found by a test and is reproduced on every CI run.

## Where the test environment differs from a real store

mock.shop is the documented way to build a Shopify storefront without an account, and these tests
use it. It is not a full Shopify store, and three differences matter for test coverage, because a
test that passes here would not prove the real store behaves correctly. Each one has a
characterisation test (`api/` folder "Known gaps in mock.shop") that fails if mock.shop changes.

| ID | Behaviour on mock.shop | Real Shopify Storefront API | Impact on testing |
|---|---|---|---|
| GAP-01 | A sold-out variant (leggings) is added to a cart with no error or warning | Rejected with a user error (not enough stock) | Overselling protection can only be tested through the UI (the disabled "Sold out" button) or on a real store |
| GAP-02 | A variant id that does not exist creates a cart line | User error: merchandise does not exist | Bad-data handling in the cart cannot be tested here |
| GAP-03 | `products(first: 300)` returns everything | `first` above 250 is an error | Pagination limits must be tested against a real store |

## Observations (not defects)

- **Price outlier:** "Gray Leather Sneakers" costs 1000.00 CAD, more than 5 times the catalogue
  median (90.00), while "White Leather Sneakers" costs 90.00. On a real store this check
  (`api/` "Catalogue rules hold for every product", logged on every run) would go to the
  merchandiser to confirm: typo or intended.
- **Optimistic cart:** the cart shows a new line before Shopify confirms it, with its buttons
  disabled. In the first CI runs, a test that went to `/cart` straight after "Add to cart" found an empty cart: the add was lost. Tests now wait for the
  confirmation; whether to warn the shopper is a product decision.

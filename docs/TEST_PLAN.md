# Test plan: Shopify storefront

**System under test:** a Shopify Hydrogen storefront (Shopify's `mock-shop-starter`, pinned to commit
`bb4dfb4`) backed by the Shopify Storefront API (mock.shop's "demostore" catalogue: 29 products,
8 collections). Plus a native Android shopping app (Sauce Labs My Demo App 2.3.0), standing in for a
merchant's mobile app.

**Why this pair:** a Shopify agency ships themes and headless storefronts that most shoppers use on
phones, often alongside a mobile app. Both need the same coverage: catalogue, product options,
cart, checkout hand-off, mobile layouts and accessibility.

## 1. Scope

| In scope | Out of scope here (and why) |
|---|---|
| Catalogue, collections, search | Shopify admin: products, inventory, discounts (needs a real store) |
| Product page: options, variant prices, sold-out state | Payment gateways and real checkout (mock.shop checkout is simulated) |
| Cart: add, quantities, remove, totals, persistence, discount codes | Shipping rates, taxes, order emails (need a real store) |
| Storefront API contract (GraphQL), errors, pagination | Shopify apps and theme customiser settings |
| Desktop: Chrome, Firefox, Safari engines | Real devices: covered by emulation here; real-device runs listed in section 8 |
| Phones: Android and iOS viewports; native Android app | Load testing at scale (the API is a shared public service; see section 5) |
| Accessibility (WCAG 2.1 AA, automated plus targeted checks) | Security testing |

## 2. Risks, ranked

| # | Risk | Impact | Likelihood | Covered by |
|---|---|---|---|---|
| R1 | Cart total wrong after quantity changes or several products | Lost revenue, chargebacks | Medium | API cart tests, UI cart tests, Android cart tests |
| R2 | Variant price or availability not updated when options change | Wrong price charged, oversold stock | Medium | UI variant test, API catalogue rules |
| R3 | Sold-out items can be bought | Oversold stock, cancellations | Medium | UI sold-out test; API gap noted (FINDINGS GAP-01) |
| R4 | Checkout unreachable (no or broken checkout URL) | Zero conversion | Low | API https checkout URL, UI checkout link |
| R5 | Broken on phones (most Shopify traffic) | Lost mobile sales | Medium (found) | Mobile viewports, Android app suite, BUG-005..008 |
| R6 | Screen-reader and keyboard users blocked | Lost customers, legal exposure | High (found) | axe scans, BUG-001..004 |
| R7 | Search misses products or returns junk | Lost discovery | Low | API and UI search tests |
| R8 | Slow responses at peak (sales, launches) | Abandoned carts | Medium | JMeter baseline; real load test on the merchant's store |
| R9 | Test environment hides real-store behaviour | False confidence | Medium (found) | Known-gap tests, FINDINGS GAP-01..03 |

## 3. Test levels and types

| Type | Tool | Where | When |
|---|---|---|---|
| API functional and contract | Postman collection, Newman in CI | `api/` | every push |
| UI end-to-end | Playwright (TypeScript), 5 browser/device profiles | `e2e/` | every push |
| Accessibility | axe-core via Playwright, baseline of known issues, targeted checks | `e2e/a11y.spec.ts` | every push |
| Mobile app | Appium (Java, TestNG) on an Android emulator | `android/` | every push |
| Performance baseline | JMeter, results checked against service levels | `perf/` | every push, weekly |
| Exploratory | session charters (section 7) | manual | each release |
| Regression | everything above, plus the weekly scheduled run | CI | weekly and on change |

## 4. Environments and data

- Storefront: built and served by Hydrogen's production preview server (`npm run preview`), the
  same build that would deploy to Shopify Oxygen.
- API: mock.shop, tokenless. The Postman collection switches to a real store by changing the
  environment file (`api/real-store.example.postman_environment.json`); the token lives in Postman,
  never in git.
- Test data is read from the API at run time (variant prices, search counts), so a catalogue change
  does not break tests that are still right.
- Android: Pixel 6 profile, Android 14 (API 34) emulator; app reset (data cleared) before every test.

## 5. Performance approach

The default target is a shared public service, so the JMeter plan runs as a **baseline**: 2 users,
30 requests a minute, one shopper journey (browse, search, product, add to cart, view cart), with
p95 at most 2.5 s and at most 1% errors per request type, and p95 at most 5 s for the whole five-request journey. The same plan takes `-Jhost`, `-Jthreads`
and `-Jthroughput` for a real load test against a merchant's own staging store, which is where
peak-sale load belongs.

## 6. Entry and exit criteria

**Entry:** build passes; the store starts; API health request returns `shop.name`.

**Exit (release):**
- All automated suites pass on every profile.
- No open Critical or High defects; Medium defects have an owner and a date.
- No *new* accessibility violation compared with the baseline.
- Performance baseline within the service levels.
- Exploratory charters for changed areas done and written up.

## 7. Exploratory charters

| Charter | Time box |
|---|---|
| Explore variant selection with combined listings (colour links to another product) to find cases where price, image or availability disagree | 45 min |
| Explore the cart drawer with fast repeated taps on +/- and remove, on a throttled 3G connection, to find double-counting or stale totals | 30 min |
| Explore the store with a screen reader (NVDA / TalkBack) to find steps a blind shopper cannot finish | 60 min |
| Explore discount links (`/discount/CODE`) with valid, invalid and expired codes to find misleading messages | 30 min |

Session notes use: charter, tester, date, duration, areas covered, bugs, questions, follow-ups.

## 8. Not covered yet, and what it would take

- **Real devices:** run the Playwright mobile profiles and the Appium suite on a device cloud.
- **Real checkout, shipping, tax:** a Shopify development store (free with a Partner account).
- **Visual regression:** screenshot comparison of key pages per theme release.

## 9. Defects

**Severity** (impact on the shopper): Critical, cannot buy; High, can buy but something important
is wrong (price, quantity, data); Medium, a workaround exists; Low, cosmetic.
**Priority** (when to fix) is set with the product owner.

**Life cycle:** New → Triaged (severity, priority, owner) → In progress → Fixed → Verified (retest
plus regression) → Closed; or Rejected / Duplicate / Deferred with a reason. Every report has
steps, expected and actual results, environment and evidence. Found defects: [FINDINGS.md](../FINDINGS.md).

**Where this sits in the STLC:** requirement analysis (sections 1-2), test planning (this
document), test case design ([test-cases.csv](test-cases.csv)), environment setup (section 4),
execution (CI), closure (the run summaries and FINDINGS.md).

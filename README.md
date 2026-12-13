# Shopify store QA

[![qa](https://github.com/Vkn5712/shopify-store-qa/actions/workflows/qa.yml/badge.svg)](https://github.com/Vkn5712/shopify-store-qa/actions/workflows/qa.yml)

QA for an online store the way a Shopify agency ships them: a **Shopify Hydrogen storefront** on the
Shopify Storefront API, and a **native Android shopping app**. A test plan and test cases first, then
automated API, UI, accessibility, mobile and performance testing, all running in GitHub Actions, and
the defects found written up as bug reports.

| What | Under test | Tools | Where |
|---|---|---|---|
| Test plan, risks, test cases, defect life cycle | everything below | Markdown, CSV | [docs/](docs) |
| API functional tests | Shopify Storefront GraphQL API: catalogue rules, search, full cart lifecycle, errors | **Postman**, Newman | [api/](api) |
| UI end-to-end | Hydrogen storefront on Chrome, Firefox, Safari, an Android phone and an iPhone | Playwright (TypeScript) | [e2e/](e2e) |
| Accessibility | home, collection, product, cart, search (WCAG 2.1 AA) | axe-core + targeted checks | [e2e/a11y.spec.ts](e2e/a11y.spec.ts) |
| Mobile app | Android shopping app on an Android 14 emulator | **Appium** (Java, TestNG) | [android/](android) |
| Performance | shopper journey: browse, search, product, add to cart, view cart | **JMeter** | [perf/](perf) |
| Findings | 8 defects, 3 environment gaps, observations | | [FINDINGS.md](FINDINGS.md) |

## Results (CI run of 13 Dec 2026, all jobs green)

| Suite | Result |
|---|---|
| Postman / Newman | 23 requests, 74 assertions, 0 failed |
| Playwright: Chrome, Firefox, Safari (WebKit) | 9 passed, 1 skipped each (the phone-menu test only runs on phone viewports) |
| Playwright: Android phone (Pixel 7), iPhone 15 | 10 passed each |
| Playwright: accessibility | 7 passed (5 axe scans checked against a baseline, 2 known defects marked `test.fail`) |
| Appium on an Android 14 emulator | 18 passed: 14 checks plus 4 known defects that failed as expected |
| JMeter, 2 users, 60 requests | 0 errors; every request's p95 under 2.5 s; the five-request journey's p95 2.6 s, under its 5 s limit |

JMeter response times from that run (12 samples per request, so p95 is the slowest sample):

| Request | Median ms | p95 ms |
|---|---|---|
| 01 Browse: product list | 109 | 1794 |
| 02 Search | 92 | 158 |
| 03 Product page | 92 | 173 |
| 04 Add to cart (create cart) | 110 | 124 |
| 05 View cart | 87 | 2257 |
| Whole journey | 570 | 2638 |

Medians stay near 100 ms; the large p95 values are single slow responses from a shared public API.
Each request has to stay under 2.5 s at p95, and the whole journey under 5 s. This is a
response-time baseline at low load, not a load test: mock.shop is a shared Shopify service, and
the plan's 30 requests a minute is set to stay polite to it. Point the same plan at your own store
with `-Jhost=... -Jthreads=...` for real load.

## Defects found

| ID | Where | Severity | Summary |
|---|---|---|---|
| BUG-001 | Storefront, product page | High | The selected size and colour are not announced to screen readers (no `aria-pressed`) |
| BUG-002 | Storefront, header on phones | Medium | The menu button's accessible name is "☰" |
| BUG-003 | Storefront, cart drawer | Medium | A button with no name (axe: critical) |
| BUG-004 | Storefront, cart drawer | Low | `role="group"` on the subtotal breaks its list semantics |
| BUG-005 | Android app | Critical | Opening the second product crashes the app (planted in the demo app) |
| BUG-006 | Android app | Critical | Opening any product after the sixth crashes the app |
| BUG-007 | Android app | Medium | The cart badge is wrong after Android's Back button (the cart itself is fine) |
| BUG-008 | Android app | Medium | Closing the app empties the cart |

Each defect has steps, expected and actual results, and a suggested fix in [FINDINGS.md](FINDINGS.md),
and a test that is marked as an expected failure. When someone fixes the defect, that test starts
"failing" and says so, so the bug report gets closed instead of going stale.

**Where the test environment is not a real store:** mock.shop accepts a sold-out item into a cart,
creates cart lines for products that do not exist, and ignores Shopify's 250-item page limit. A
real store rejects all three. These are recorded as characterisation tests ("known gaps"), so the
suite does not claim to test what this environment cannot show.

## What is being tested

- **Storefront:** Shopify's own Hydrogen starter ([Shopify/mock-shop-starter](https://github.com/Shopify/mock-shop-starter)),
  cloned at a pinned commit by [scripts/setup-store.sh](scripts/setup-store.sh) and not modified, built and
  served with Hydrogen's production preview server. It runs against **mock.shop**, Shopify's
  tokenless Storefront API for building stores without an account (29 products, 8 collections,
  real cart mutations, simulated checkout). No real orders or payments are involved.
- **Android app:** Sauce Labs' My Demo App 2.3.0, an open-source shopping app made for test practice,
  downloaded from its GitHub release in CI.
- To run the API tests against a real store, switch the Postman environment to
  [api/real-store.example.postman_environment.json](api/real-store.example.postman_environment.json)
  and put the Storefront token in Postman, not in git.

## Approach notes

- **Test data comes from the API at run time.** UI tests ask the Storefront API for variant prices and
  search counts, so a catalogue change does not break a test that is still right.
- **Hydrogen's optimistic cart:** a new cart line appears before Shopify confirms it. Tests wait for
  the confirmation (the line's buttons become enabled); the first CI runs, which did not, lost the
  item when they navigated away.
- **Accessibility baseline:** known violations are listed in `e2e/a11y-baseline.json`; any new kind of
  violation fails the run.
- **Performance is a baseline, not a load test:** the default target is a shared public service, so
  the JMeter plan runs 2 users at 30 requests a minute and checks p95 and errors per request. With 12
  samples per request type, "p95" is effectively the slowest sample. The same plan takes `-Jhost`,
  `-Jthreads` and `-Jthroughput` for real load against a store you own.
- **CI emulator realities:** the Android job enables KVM, turns off "app isn't responding" system
  dialogs (the launcher on CI emulators stalls and its dialog covered the app), resets the app
  before every test, and saves the device log, which is where the crashes behind BUG-005 and
  BUG-006 showed up.
- **A gate that could not fail, found and fixed:** the first version of the JMeter check piped its
  output through `tee`, so a failed check still left the job green. That run's journey p95 (2.6 s)
  had broken the 2.5 s single-request limit unnoticed. The step now runs with `pipefail`, and the
  journey, five requests in a row, has its own 5 s limit.
- **Claims are checked, and one was withdrawn:** a test written for a suspected "Back closes the
  app" defect passed instead of failing, so that claim was dropped; the real Back-button problem
  (BUG-007, a stale cart badge) was pinned down with a second test that checks the cart itself.

## Run it

```bash
npm ci
npm run test:api                       # Postman collection via Newman, against mock.shop

bash scripts/setup-store.sh            # fetch the storefront (pinned)
(cd store && npm ci)
npx playwright install
npm run test:e2e                       # builds and starts the store, then runs every profile

jmeter -n -t perf/storefront-journey.jmx -l results.jtl && python perf/check_results.py results.jtl
```

Android (needs an emulator or device, Appium 4 and the UiAutomator2 driver):

```bash
curl -L -o android/apps/mda.apk https://github.com/saucelabs/my-demo-app-android/releases/download/2.3.0/mda-2.3.0-27.apk
appium &   # in another terminal
cd android && ./gradlew test -PappPath=$PWD/apps/mda.apk
```

## License

MIT for this repository's code. The storefront (Shopify, MIT) and the Android demo app (Sauce Labs)
are fetched at test time and not included.

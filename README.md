# Automation Exercise – UI Test Automation

Automated end-to-end tests for [Automation Exercise](https://automationexercise.com), a demo e-commerce site built for practicing test automation.

I've worked mostly in manual testing, and I built this project to practice automation the way it's done on real teams: a framework that's easy to extend, tests that don't depend on each other, and a CI pipeline that runs them on every change.

## Tech stack

- Java 21
- Selenium WebDriver 4 (Selenium Manager handles the browser drivers)
- REST Assured for the API tests
- TestNG for running tests and assertions
- Maven
- GitHub Actions for CI

## Project structure

```
src/test/java
├── base     # BaseTest: starts and closes the browser, blocks ads, handles the consent popup
├── pages    # page objects (BasePage plus one class per page or flow)
├── flows    # reusable steps used by several tests, e.g. registering a user
├── tests    # UI tests, grouped by feature
└── api      # API tests
 
src/test/resources   # files used by tests (e.g. the Contact Us upload)
```

## What's covered

**UI tests**

| Area | Tests |
|------|-------|
| Home page | Page loads; footer subscription works |
| Registration | Register a new user and delete the account; registering with an email that already exists shows an error |
| Login / logout | Login with valid credentials; login with an unknown email shows an error; logout returns to the login page |
| Contact Us | Submit the form with a file upload and accept the confirmation alert |
| Products | Search returns matching products; a nonsense search returns nothing; product details page shows the product you clicked |
| Cart | Add products and check names, quantities and totals; remove a product and check the right one is gone |
| Checkout | Full order as a registered user: cart, delivery address, payment and order confirmation |

**API tests**

| Area | Tests |
|------|-------|
| Products | Get all products; POST to the products list is rejected (405); search by term; search without the parameter (400) |
| Accounts | Create and delete an account; verify login with valid credentials; verify login with invalid credentials (404) |

## A few decisions worth explaining

- **Page Object Model.** Locators and page actions live in the page classes, so the tests only describe the flow and what's expected. When the site changes, I fix one page class instead of many tests.
- **Explicit waits only.** Every click and text input goes through `BasePage`, which waits until the element is visible or clickable. There's no `Thread.sleep` anywhere.
- **`data-qa` selectors where possible.** The site has `data-qa` attributes meant for testing, and they're much more stable than selectors based on layout or styling.
- **Each test sets up and cleans up its own data.** Tests that need a user register one with a unique email and delete the account at the end, so tests never depend on each other or leave accounts behind.
- **Registration is treated as setup, not as part of every test.** Tests like login and checkout register their user through `UserFlows` without asserting on it. Registration has its own test, so if it breaks, that's the test that tells me.
- **Ads are blocked at the network level.** The site shows Google ads, including full-page ones that cover the content. Instead of trying to close them, the tests block the ad domains through Chrome DevTools Protocol, so the ads never load.
- **The consent popup is optional.** It only shows up for visitors from the EU, so it's accepted if it appears and ignored otherwise. That way the same tests work locally and in CI.
- **Checkout is split into two page objects.** `CheckoutPage` covers the checkout and order confirmation, and `PaymentPage` covers the card form on its own, so payment-specific tests could be added later without bloating the checkout class.

## Things I found about the site along the way

- **Search also matches categories, not just product names.** Searching for "top" returns a shirt filed under *Tops & Shirts*. That looks intended, so the search tests use a term ("jean") that appears in both names and categories.
- **The API always returns HTTP 200,** even for errors. The real status code is in the response body as `responseCode`, so the API tests check both.
- **API responses are JSON sent as `text/html`,** so REST Assured doesn't parse them automatically. The tests parse the body with `JsonPath` instead.

## CI

Tests run with GitHub Actions:

- **On every push and pull request**, a quick **smoke** set runs (tests tagged with the TestNG group `smoke`).
- **Every night, and on demand** with the "Run workflow" button, the **full regression** suite runs.
- `main` is protected: changes go through pull requests, and the test check has to pass before merging.
- Test reports are uploaded as an artifact on every run, including failed ones.

The site shows a bot-check page to traffic from GitHub's own runners, so CI runs on a **self-hosted runner** instead. Chrome runs headless there, while local runs open a normal browser window.

## Running the tests

You'll need JDK 21, Maven and Google Chrome.

Run everything:

```bash
mvn test
```

Run only the smoke tests:

```bash
mvn test -Dgroups=smoke
```

You can also run a single test class from IntelliJ with the green arrow next to the class name.

## What I'd add next

- Allure reports
- Running tests in parallel
- Registering users through the API in `UserFlows`, to speed up the UI tests that only need a user as setup
- A Postman collection with the API requests

# Tip Calculator

[![UI tests](https://github.com/t605/TipCalculator/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/t605/TipCalculator/actions/workflows/ui-tests.yml) [![API tests](https://github.com/t605/TipCalculator/actions/workflows/api-tests.yml/badge.svg)](https://github.com/t605/TipCalculator/actions/workflows/api-tests.yml) [![API checks and deploy](https://github.com/t605/TipCalculator/actions/workflows/api.yml/badge.svg)](https://github.com/t605/TipCalculator/actions/workflows/api.yml) [![Mobile tests](https://github.com/t605/TipCalculator/actions/workflows/mobile-tests.yml/badge.svg)](https://github.com/t605/TipCalculator/actions/workflows/mobile-tests.yml) [![Load test](https://github.com/t605/TipCalculator/actions/workflows/load-test.yml/badge.svg)](https://github.com/t605/TipCalculator/actions/workflows/load-test.yml) [![Deploy](https://github.com/t605/TipCalculator/actions/workflows/deploy.yml/badge.svg)](https://github.com/t605/TipCalculator/actions/workflows/deploy.yml) [![Android APK release build](https://github.com/t605/TipCalculator/actions/workflows/android.yml/badge.svg?event=release)](https://github.com/t605/TipCalculator/actions/workflows/android.yml)

**[Home](https://github.com/t605/TipCalculator/wiki)** · [Download](https://github.com/t605/TipCalculator/releases) · [Using the app](#how-to-use) · [Testing](#testing) · [API](#api) · [Release history](CHANGELOG.md)

Works out the tip, the total and each person's share of a restaurant bill, and can show the total in a second currency. It comes as a mobile-first website and a native Android app with the same rules and design, backed by its own REST API.

It is also a testing portfolio: the website, the API and the Android app are tested here with Playwright, Postman, Appium and k6 (see [Testing](#testing)). The site is open as a practice target too: every control has a stable test id, and [the rules](#rules-to-test-against) say exactly what it should do.

| App | Get it |
|---|---|
| **Website** | https://t605.github.io/TipCalculator/ |
| **Android app** (Kotlin, Android 7 or newer) | [Download the APK](https://github.com/t605/TipCalculator/releases/latest/download/TipCalculator.apk), then see [how to install it](docs/ANDROID.md) |

**Current version:** 1.2.0 (see [CHANGELOG.md](CHANGELOG.md))

## Screenshot
<img src="docs/screenshots/web.png" alt="The web app on a phone-width screen with a 321.00 bill split between 2" width="360">

## Contents
- [Features](#features)
- [How to use](#how-to-use)
- [Currencies and exchange rates](#currencies-and-exchange-rates)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Project structure](#project-structure)
- [Deployment](#deployment)
- [API](#api)
- [Testing](#testing)
- [Testing the web app yourself](#testing-the-web-app-yourself)

## Features
- **Instant results:** tip amount, total, tip per person and total per person update as you type.
- **Free tip percentage** from 0 to 100%, because usual tips differ by country.
- **Bill splitting** between 1 and 5 people. When the even share has to be rounded (10.00 / 3 = 3.33 each), a short note says who pays the difference ("Rounded: 1 person pays 3.34 USD").
- **Eight currencies** (USD by default; EUR, GBP, ILS, PLN, CZK, HUF, CHF), each written the way it usually is: `1,234.50` USD, `1.234,50` EUR, `1 234,50` PLN, `1'234.50` CHF, `1 235` HUF. The list comes from the app's own [API](#api), so a currency added there appears here too.
- **Currency conversion:** show the total in a second currency, with the exchange rate and its date. Works offline with the last saved rates.
- **Clear validation:** out-of-range input is marked with an error message and the results show "—" instead of a wrong number.
- **Share result** through the phone's share sheet, or copied to the clipboard in desktop browsers.
- **Two ways to install:** the website as a PWA, or the native Android app (no web page inside). Both have the same Dark SaaS Glass design, made for phone screens.
- **Private by design:** no account, no tracking; nothing is stored except the day's exchange rates.

## How to use
1. Enter the bill amount (comma or dot both work) and pick its currency.
2. Enter the tip percentage. The tip amount and the total appear at once.
3. Optional: in **Convert to**, choose a second currency to see the total in it.
4. Optional: tap **Are you splitting the bill?** to open it and enter the number of people (1-5) to see each person's share.
5. Tap **Share result** to send the summary, or **Clear all changes** to start again (empty bill, tip and number of people, USD).

### Install on your phone
- Android app: download the APK and follow [docs/ANDROID.md](docs/ANDROID.md). It is not on Google Play.
- Website on Android (Chrome, Edge, Samsung Internet): open the site, then menu > **Install app** or **Add to Home screen**.
- Website on iPhone (Safari): open the site, then **Share** > **Add to Home Screen**.

## Currencies and exchange rates
Both apps follow the same steps. On opening, the app asks its own [API](#api) for its currency list (`GET /v1/currencies?enabled=true`). Until the answer comes, and whenever the API does not answer, it uses its own eight currencies, so it always works.

Rates come from [Frankfurter](https://frankfurter.dev), a free API with European Central Bank reference rates (no key needed). The app asks for them only when conversion is switched on, at most once a day: first from its own API (`GET /v1/rates`, which takes them from Frankfurter and keeps them for an hour), and straight from Frankfurter if the API does not answer. The rate line says which one answered. The answer is kept on the device (in the browser's localStorage on the website). Offline, it uses the last saved rates and says so; with nothing saved, it shows an error and a **Try again** button. ECB rates are published once per working day, so they are reference rates, not the rate a bank or card will charge.

## Tech stack
| Part | Built with |
|---|---|
| Website | [React 19](https://react.dev), [TypeScript](https://www.typescriptlang.org), [Vite](https://vite.dev), [vite-plugin-pwa](https://vite-pwa-org.netlify.app); plain CSS, no UI or state library |
| Android app | Kotlin, Jetpack Compose |
| API | TypeScript, Hono, Cloudflare Workers, Cloudflare D1 (database), OpenAPI |
| Tests | [Vitest](https://vitest.dev), Playwright, Postman + Newman, k6, JUnit, Compose UI tests, Appium + Python (pytest) |
| CI and hosting | GitHub Actions, GitHub Pages, Cloudflare |

## Getting started
For the website you need [Node.js](https://nodejs.org) 22 (22.12 or later) or 24; GitHub Actions uses 22. Open a new terminal after installing it.

```
git clone https://github.com/t605/TipCalculator.git
cd TipCalculator
npm install
npm run dev
```

Then open http://localhost:5173.

| Command | What it does |
|---|---|
| `npm run dev` | Start the development server |
| `npm test` | Run the site's unit tests |
| `npm run e2e` | Run the Playwright tests against the live site (first time: `npx playwright install`) |
| `npm run build` | Type-check and build to `dist/` |
| `npm run preview` | Serve the built app locally |

The other parts have their own guides:
- **Android app:** `./gradlew assembleDebug` in `android/`; needs a JDK and the Android SDK, see [docs/ANDROID.md](docs/ANDROID.md#build-on-your-own-computer).
- **Mobile tests:** `pytest` in `mobile-tests/`, with Appium running and an emulator or phone connected, see [mobile-tests/README.md](mobile-tests/README.md).
- **API:** see [api/README.md](api/README.md).

## Project structure
```
src/                 website: interface (App.tsx), calculation (calc.ts), money format,
                     currencies, exchange rates, and their unit tests (*.test.ts)
android/             native Android app (Kotlin, Jetpack Compose) with its unit and on-screen tests
api/                 REST API (Cloudflare Workers) with its tests and OpenAPI description
e2e/                 Playwright tests of the website
postman/             Postman collection and environment, run by Newman
mobile-tests/        Appium + Python tests of the Android app
load/                k6 load test of the API
test-data/           sample API and Frankfurter answers used by the tests
docs/                Android guide, first-time setup and troubleshooting
.github/workflows/   tests, builds and deploys in GitHub Actions
```

## Deployment
- **Website:** a push to `main` that touches it runs the unit tests, builds the app and publishes it to GitHub Pages (repository **Settings > Pages > Source: GitHub Actions**). The build uses relative paths, so it works under any repository name.
- **API:** a push to `main` that touches it is tested and then deployed to Cloudflare Workers.
- **Android app:** publishing a GitHub release builds the signed `TipCalculator.apk` and attaches it to that release.

## API

Tip Calculator has its own REST API on Cloudflare Workers (version 1.0.0): tip calculation, currencies, exchange rates and saved bills, with GET, POST, PUT, PATCH and DELETE, token login with two roles, and a nightly reset of the test data. Documentation: [tip-calculator-api.yeruhi.workers.dev/v1/docs](https://tip-calculator-api.yeruhi.workers.dev/v1/docs). Code, error codes and how to run it: [api/README.md](api/README.md). How it is tested: see [Testing](#testing) below.

## Testing

This project is a portfolio of web, API and mobile testing: both apps, the API and every kind of test below are built here and run in GitHub Actions or by hand. The badges at the top show the latest result of each workflow; the Android APK badge is for the last release build.

| What | Tool | How it runs | Result |
|---|---|---|---|
| UI tests of the site | Playwright | Every night at 04:30 UTC, after every site deploy, when the tests change, by hand | [Latest report](https://t605.github.io/TipCalculator/reports/playwright/) |
| API tests | Postman collection run by Newman | Every night at 04:17 UTC, after every API deploy, when the collection changes, by hand | [Latest report](https://t605.github.io/TipCalculator/reports/postman/) |
| Mobile tests of the Android app | Appium + Python | On an emulator when the app or the tests change, by hand | Artifact `mobile-test-report` of each run |
| Android unit and on-screen tests | JUnit, Compose UI tests | On every pull request that changes the app (on-screen tests on an emulator), by hand; the unit tests also before each release build | Workflow "Android APK" |
| API unit tests | Vitest | On every push or pull request that changes the API, before the deploy | Workflow "API checks and deploy" |
| Site unit tests | Vitest | Before every deploy of the site | Workflow "Deploy to GitHub Pages" |
| Load test of the API | k6 | By hand only (10 users for 1 minute, read-only) | Artifact `k6-report` of each run |
| Test cases and runs | Jira + AIO Tests | By hand, test cycles with reports attached | Jira space "Tip Calculator QA" (TC), on request |

### UI tests (Playwright)
The tests are in [e2e/](e2e/) and run in desktop Chrome and in a phone-sized browser (Playwright's Pixel 7 profile): the calculation and splitting, input errors (tip above 100%, more than 5 people), Clear all changes, currency conversion, Share, and exchange rates with the server's answer replaced by fixed test data (`page.route()`), so the results are predictable and the error and offline states can be checked. How to install and run them: [e2e/README.md](e2e/README.md).

### API tests (Postman and Newman)
The collection in [postman/](postman/) checks the public Frankfurter exchange-rate API the site falls back to (folders 1-4) and every endpoint of the API (folder 5): health and version, calculation, login and roles, currencies (full CRUD), bills (full CRUD), exchange rates and the reset, with positive and negative checks (status codes, error codes, the shape of each answer). Each folder has a short description of what it checks. Passwords are never stored in the collection or the reports; GitHub keeps them as secrets. How to run it yourself: [postman/README.md](postman/README.md).

### Mobile tests (Appium)
The tests in [mobile-tests/](mobile-tests/) tap, type and read the screen of the Android app: the empty start, tip and total, splitting and the rounding note, both input errors, Clear all changes, the euro format, currency conversion, the share sheet and the version. They find controls by the same names as the website's `data-testid`, which the Android app exposes as `resource-id`. GitHub Actions runs them on an Android 14 emulator; they can also be run on a phone connected by USB. Setup: [mobile-tests/README.md](mobile-tests/README.md).

### Load test (k6)
[load/api-load.js](load/api-load.js) sends read-only requests to the live API from 10 virtual users for 1 minute and fails if more than 1% of requests fail or the 95th percentile is slower than 800 ms. It stays small on purpose, inside Cloudflare's free limits. How to run it on Windows or in Actions: [load/README.md](load/README.md).

### Test management (Jira and AIO Tests)
The test plan lives in its own Jira space with its own epic. Every case has an objective, test data, numbered steps and expected results, and is marked by how it is run: manual UI, Postman, Newman, Playwright or k6. Runs are recorded in AIO Tests cycles with the reports from this repository attached. The Jira space is private; access on request.

### First-time setup and common problems
Installing Node.js, winget, Playwright, Newman and k6 on a new computer (once, before the first test run), and fixes for the usual errors: [docs/TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md).

## Testing the web app yourself

The site is also open as a practice target for web test automation (Playwright, Selenium, Cypress). The rules and selectors below say exactly what it should do.

### Where to run the tests
- Locally: `npm run dev`, then http://localhost:5173.
- The live site: https://t605.github.io/TipCalculator/

### Stable selectors (`data-testid`)
Prefer these over text or CSS classes; they do not change when the design changes. The Android app uses the same names as `resource-id` (the `data-*` and `aria-*` attributes below are on the website only).

| data-testid | What it is |
|---|---|
| `app-title`, `logo` | Heading and panda logo |
| `bill-input` | Bill amount (accepts comma or dot) |
| `currency-select` | Bill currency, USD by default; its `data-source` is `api` once the API's list has arrived, `built-in` until then or when the API does not answer |
| `tip-input` | Tip percent, 0-100 |
| `tip-error` | Error under Tip, only while the tip is above 100 |
| `tip-amount`, `total` | Results in the bill currency |
| `convert-select` | "Convert to"; value `""` means No conversion |
| `converted-total` | Total in the second currency (only while a second currency is chosen) |
| `rates-note` | Rate line; its `data-status` is `loading`, `ready`, `saved` (offline copy) or `error`, and its `data-source` is `api` or `frankfurter` (who sent the rates) |
| `rates-retry` | "Try again", only when `data-status="error"` |
| `split-toggle` | Opens and closes the split section (`aria-expanded`) |
| `split-body` | Split section, only while open |
| `people-input` | Number of people, 1-5 |
| `people-error` | Error under Number of people, only while it is 0 or above 5 |
| `tip-per-person`, `total-per-person` | Per-person results |
| `split-rounding-note` | Under Total per person, only when the rounded shares don't add up to the total, e.g. `Rounded: 1 person pays 3.34 USD` for 10.00 split between 3 (3 x 3.33 = 9.99) |
| `converted-per-person` | Total per person in the second currency |
| `share-button`, `clear-button` | Footer buttons |
| `app-version` | App version under the footer buttons, e.g. `Version 1.2.0` |
| `share-note` | Short message after Share ("Copied to clipboard", "Could not share", "Fix the highlighted field first") |

Every field also has a visible label, so `getByLabel('Bill')`, `getByLabel('Total')` and `getByRole('button', { name: 'Clear all changes' })` work too. Invalid fields get `aria-invalid="true"`.

### Rules to test against
- Defaults (also after "Clear all changes"): Bill, Tip and Number of people empty (their placeholders show `0.00`, `0` and `1`), USD, split section closed, no conversion. Every result shows `0.00`.
- Example: bill `321.00`, tip `10`, 2 people gives tip `32.10`, total `353.10`, per person `16.05` and `176.55`.
- Rounding: bill `10`, no tip, 3 people gives `3.33` per person and the note `Rounded: 1 person pays 3.34 USD`; bill `20`, 3 people gives `6.67` and `Rounded: 1 person pays 6.66 USD`; an even split (bill `10`, 2 people) shows no note.
- Bill: letters and extra separators are removed while typing; empty counts as 0.
- Tip: empty counts as 0%. `0` and `100` are valid; `100.01` and above show "Tip must be from 0 to 100%" and every result shows `—`.
- People: empty counts as 1. `1` and `5` are valid; `0` or `6`-`99` show "Number of people must be from 1 to 5" and every result shows `—`. Only digits can be typed, at most two.
- Money format is fixed per currency (it does not depend on the browser's language): USD/GBP/ILS `1,234.50`, EUR `1.234,50`, PLN/CZK `1 234,50` (plain space), CHF `1'234.50`, HUF `1 235` (no decimals).
- "Convert to" lists every currency except the bill currency. Choosing the same currency for the bill switches conversion off.
- Both selects show the API's switched-on currencies: the site's eight in their usual order, then any added in the API (for example SEK). A currency switched off in the API disappears; if it was chosen, the bill goes back to USD and conversion to No conversion.
- With the sample rates below and the example above (bill `321.00`, tip `10`, 2 people), choosing ILS gives `1 USD = 3.2000 ILS · rates of 2026-12-14 (Frankfurter via Tip Calculator API)` from the API, or `… (Frankfurter)` when the rates came straight from Frankfurter, Total in ILS `1,129.92` and per person `564.96`; offline it says `offline, saved rates of …`.

### Making currencies and exchange rates predictable
The page makes up to three requests, and a test can answer each one itself:

| Request | Sample answer |
|---|---|
| `GET https://tip-calculator-api.yeruhi.workers.dev/v1/currencies?enabled=true` (on page load) | `test-data/api-currencies.json`: the eight currencies plus SEK |
| `GET https://tip-calculator-api.yeruhi.workers.dev/v1/rates?base=USD&quotes=...` (when conversion is switched on) | `test-data/api-rates.json` |
| `GET https://api.frankfurter.dev/v2/rates?base=EUR&quotes=USD,GBP,ILS,PLN,CZK,HUF,CHF` (only if the API's rates fail) | `test-data/frankfurter-rates.json` |

Both rate samples use the same round numbers (1 EUR = 1.25 USD = 4 ILS, so 1 USD = 3.2 ILS). Start each test with clean storage, because the app keeps the downloaded rates for the day in localStorage under `tip-calculator:rates`.

Playwright example:

```ts
import { test, expect } from '@playwright/test'

// Block the service worker, so page.route sees the rate request.
test.use({ serviceWorkers: 'block' })

test('converts the total to ILS', async ({ page }) => {
  await page.route('**/v1/currencies**', (route) => route.fulfill({ path: 'test-data/api-currencies.json' }))
  await page.route('**/v1/rates**', (route) => route.fulfill({ path: 'test-data/api-rates.json' }))
  await page.goto('http://localhost:5173')
  await expect(page.getByTestId('currency-select')).toHaveAttribute('data-source', 'api')
  await page.getByTestId('bill-input').fill('321.00')
  await page.getByTestId('tip-input').fill('10')
  await page.getByTestId('split-toggle').click() // the split section starts closed
  await page.getByTestId('people-input').fill('2')
  await page.getByTestId('convert-select').selectOption('ILS')
  await expect(page.getByTestId('rates-note')).toHaveAttribute('data-status', 'ready')
  await expect(page.getByTestId('rates-note')).toHaveAttribute('data-source', 'api')
  await expect(page.getByTestId('converted-total')).toHaveText('1,129.92')
})
```

The API is down: `route.abort()` the two API requests and answer Frankfurter with `test-data/frankfurter-rates.json`. The page then shows its own eight currencies (`data-source="built-in"`) and the rate line ends in `(Frankfurter)` with `data-source="frankfurter"`, with the same numbers.

Error and offline cases: abort or answer `route.fulfill({ status: 503 })` both the API's rates and Frankfurter (no saved rates gives `data-status="error"` and the Try again button), or first save rates for an earlier day in localStorage and then abort both (gives `data-status="saved"`).

Share: desktop Chromium usually has no share sheet, so the app copies the text instead; grant `clipboard-read` and `clipboard-write` permissions to check the copied text.

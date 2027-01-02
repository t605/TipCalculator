# Changelog

All notable changes to Tip Calculator are listed here.
Versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.2.0] - 2027-01-02

### Added
- Android app: a native app in Kotlin (Jetpack Compose) with the same rules and the same Dark SaaS Glass look as the website. No web page inside. Its launcher icon is a hand with three coins on violet. This release carries it as `TipCalculator.apk`; see [docs/ANDROID.md](docs/ANDROID.md).
- Mobile tests for the Android app in Python with Appium: see [mobile-tests/](mobile-tests/).
- Rounding note in the split: 10.00 split between 3 shows 3.33 each, which adds up to 9.99, so a note under Total per person now says `Rounded: 1 person pays 3.34 USD` (`data-testid="split-rounding-note"`). It also covers a share rounded up (20.00 / 3 = 6.67 each, 1 person pays 6.66), more than one person (10.02 / 4: 2 people pay 2.51) and currencies without decimals (HUF). No note when the split is even. Found thanks to feedback on LinkedIn.

### Changed
- README: both apps (website and Android) with a screenshot, and a Testing section with every kind of test in the project (Playwright, Postman and Newman, unit tests, k6, Appium, Jira and AIO Tests), where each runs and where its report is, with workflow badges.

## [1.1.0] - 2026-12-19

The site now uses its own API (stage 9a of the API plan).

### Added
- The currency list comes from the Tip Calculator API (`GET /v1/currencies?enabled=true`): a currency the admin adds there, for example SEK, appears in both selects with its own money format; one switched off disappears. Until the API answers, and whenever it doesn't, the site uses its own eight currencies.
- `data-source` on `currency-select` (`api` or `built-in`) and on `rates-note` (`api` or `frankfurter`), so tests can see where the data came from.
- Sample API answers for UI tests: `test-data/api-currencies.json` and `test-data/api-rates.json`.

### Changed
- Exchange rates come from the API first (`GET /v1/rates`); if it does not answer, straight from Frankfurter as before. The rate line says `(Frankfurter via Tip Calculator API)` or `(Frankfurter)`.
- Rates saved by version 1.0.0 are in an older format and are downloaded again once.

## [1.0.0] - 2026-12-14

First public release. The app is ready for everyday use on a phone and as a practice target for web test automation.

### Added
- Currency conversion: "Convert to" shows the total and the total per person in a second currency, with the exchange rate and its date. Rates come from [Frankfurter](https://frankfurter.dev) (European Central Bank data, no API key), are downloaded at most once a day and are kept in the browser for offline use.
- Clear errors for out-of-range input: tip must be 0-100%, number of people must be 1-5. Invalid fields are marked and the results show "—" instead of a wrong number.
- Stable `data-testid` attributes on every control and result, plus a `data-status` attribute on the exchange-rate line, so UI tests can rely on them.
- Sample exchange-rate response (`test-data/frankfurter-rates.json`) for predictable UI tests, and a "Testing the web app" guide in the README with a Playwright example.
- App version shown under the footer buttons (`data-testid="app-version"`).

### Changed
- New Dark SaaS Glass design with the author's panda logo; made for phone screens (360-430 px wide), with large touch targets and safe-area padding.
- Bill, Tip and Number of people start empty (shown as `0.00`, `0` and `1`) instead of a sample bill of 321.00 with a 10% tip for 2 people, so you can type your own values straight away. "Clear all changes" returns to this empty state.
- The "Are you splitting the bill?" section starts closed, so it stays out of the way when you pay alone; tap it to split. "Clear all changes" closes it again.
- US dollar is now the default currency (EUR, GBP, ILS, PLN, CZK, HUF and CHF are still available).
- Tip is a free percentage field instead of preset buttons, because usual tips differ by country.
- Money is written the way each currency usually is (`1,234.50` USD, `1.234,50` EUR, `1 234,50` PLN, `1'234.50` CHF, `1 235` HUF), the same on every device.
- Output labels are linked to their values for screen readers and for `getByLabel` in tests.
- App name changed to "Tip Calculator" (the repository moves to `t605/TipCalculator`).

### Fixed
- Closing the system share sheet no longer shows an error.
- Currency options are readable in dark mode.

### Removed
- The redundant "Reload" button.

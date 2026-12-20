# Practice project

A small Playwright for Java framework that follows the rules from the lessons. It tests a demo shop that is one local HTML file, so you need no server.

Stack: Playwright 1.66.1, Cucumber 7.34.9, JUnit 5.14.5, PicoContainer, Maven, Java 17 or newer.

## Run it

```
mvn test
```

The first run downloads Playwright's browsers. To use a Chromium that is already installed:

```
PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1 mvn test -Dbrowser.path=/usr/bin/chromium
```

One scenario fails on purpose and is normally skipped. Run it to see the trace and screenshot:

```
mvn test -Dcucumber.filter.tags=@broken
```

Then open the zip file from `target/traces` on https://trace.playwright.dev.

## Where each rule lives

| Rule | Look at |
| --- | --- |
| LIFE-1, LIFE-2, STATE-2 | `support/ScenarioBrowser.java` |
| PAR-1, LIFE-3 | `support/Browsers.java` |
| REP-1 | `support/BrowserHooks.java`, `.gitlab-ci.yml` |
| STATE-1 | constructors in `steps/` |
| PAGE-1, LOC-1 | `pages/ShopPage.java` |
| ASSERT-1, NAME-1 | `steps/BasketSteps.java`, `steps/OrderSteps.java` |
| DATA-1 | `steps/CustomerData.java` |

## Things to try

1. In `BasketSteps`, replace the assertion with one that reads `textContent()` once. What happens, and which rule did you break?
2. Make the `context` and `page` in `ScenarioBrowser` static. Which scenarios fail?
3. Rename `RunCucumberTest` to `CucumberRunner`. How many scenarios run?
4. Add a "Remove from basket" button to `shop.html`, with a scenario for it. Keep to the rules.

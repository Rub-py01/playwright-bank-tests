# playwright-bank-tests

![UI tests](https://github.com/Rub-py01/playwright-bank-tests/actions/workflows/ci.yml/badge.svg)

UI tests for a demo bank, written with **Playwright for Java**, **JUnit 5** and the **Page Object** pattern.

This is a learning project: I use Selenium at work and rebuilt four scenarios from my Selenium/Cucumber project [bank-ui-automation-framework](https://github.com/Rub-py01/bank-ui-automation-framework) to learn Playwright and compare the two approaches. Target application: the public [ParaBank](https://parabank.parasoft.com) demo (fictional data only).

## Scenarios

| Test | Tag | What it checks |
|---|---|---|
| `LoginTest.loginWithValidCredentials` | smoke | register, log out, log in again, see the accounts overview |
| `LoginTest.wrongPasswordDoesNotLogIn` | regression | a wrong password does not log a registered customer in (**disabled**, see Limitations) |
| `LoginTest.unknownUserDoesNotLogIn` | regression | an unknown username does not log in (**disabled**, see Limitations) |
| `AccountsTest.openNewAccount` (savings, checking) | smoke | a new account is created and listed in the overview |
| `TransferTest` (50, plus 1, 25, 100) | smoke, regression | transfer is confirmed and both balances change by the amount |

## How it is built

- **`PlaywrightExtension`** (a JUnit 5 extension): one browser per test class, a fresh isolated browser context per test, and a `Page` injected as a test parameter. Tracing is always on; the **trace and a screenshot are saved only when a test fails**.
- **Page objects** hold locators and actions and return other page objects. Locators use roles and stable ids. There are **no sleeps and no explicit waits**: Playwright waits for elements by itself, and assertions such as `assertThat(locator).hasText(...)` retry until they pass or time out.
- **`CustomerFlow`** registers a customer and prepares accounts, so each test starts from a known state and never depends on another test.
- **Unique test data.** The demo bank is public and shared, so any username that must not exist gets a random suffix (`TestData.unique`).
- **Tags** select the suite: `smoke` (fast) and `regression`.
- **CI** runs `smoke` on every push and pull request, everything weekly or on demand, and uploads traces and screenshots of failures.

## Run it

Requires Java 17+ and Maven 3.9+. The first run downloads the browser (about 150 MB).

```bash
mvn test "-Dgroups=smoke"                                  # fast suite
mvn test "-Dgroups=smoke | regression"                     # everything
mvn test "-Dheadless=false" "-Dslowmo=300"                 # watch the browser
mvn test "-Dbase.url=https://parabank.parasoft.com/parabank"
```

### Debugging a failure

A failed test leaves `target/playwright-artifacts/<test>.zip` (trace) and `.png` (screenshot). Open <https://trace.playwright.dev> and drop the zip there to step through every action, with DOM snapshots, network calls and console output. The viewer runs in your browser; the file is not uploaded.

## Sample output

Full suite on a local run: 9 tests, 0 failures, 2 skipped (the disabled negative login tests, see Limitations).

![Test run](docs/images/test-run.png)

## Selenium vs Playwright: what I noticed

| Topic | Selenium (my other project) | Playwright (this project) |
|---|---|---|
| Waiting | Explicit `WebDriverWait` helpers in a base page | Built in auto-waiting; no wait code in page objects |
| Assertions | AssertJ on values read from the page | Web-first assertions that retry, plus AssertJ for plain values |
| Locators | CSS / XPath wrapped in `By` | Same, plus `getByRole`, `filter(has=...)` |
| Ambiguous locators | Uses the first match silently | Strict mode: fails if a locator matches more than one element. Here it exposed a hidden "Error!" heading sharing the same selector as the page title |
| Failure evidence | Screenshot on failure | Full trace (actions, snapshots, network) plus screenshot |
| Test isolation | New driver or cleared session per scenario | New browser context per test, cheap to create |
| Browsers | Real browsers through drivers, Selenium Grid | Bundled Chromium, Firefox, WebKit |
| Ecosystem in Java | Very large, years of enterprise use | Smaller community and fewer Java examples |

Neither is "better" in general. Selenium is what my current team uses, so it is the one I know deeply; Playwright removed a lot of synchronization code in this small project.

## Project layout

```
src/test/java/io/github/rubpy01/pwbank/
  support/    config and the JUnit extension that manages browser, context, page and traces
  pages/      page objects
  flows/      reusable set-up steps
  tests/      the scenarios
  utils/      test data and helpers
```

## Limitations

- **Negative login tests are disabled.** While building this project, the public demo accepted invalid credentials (an unknown username, or a wrong password for a registered customer) and signed in as another customer, so these tests cannot pass until the site behaves correctly. They are kept in the code with `@Disabled` and the reason, and they appear as skipped in the report.
- The public demo can be slow, inconsistent or unavailable, which can make a run fail for reasons unrelated to the tests.
- Chromium only; cross-browser runs are a small change in `PlaywrightExtension`.

## License

MIT
# Practice project: a two-stage sanity gate

Five sanity tests (S01, S02, S03, S07, S08) against a public demo shop, [Practice Software Testing](https://github.com/testsmith-io/practice-software-testing). The shop has no "cases", so S07 creates a contact message instead.

Stack: Playwright 1.66.1, Cucumber 7.34.9, JUnit 5.14.5, PicoContainer, Maven, Java 17 or newer.

**Be a good guest.** The shop is shared. Each run of S07 leaves one message in its public demo account. Do not run the pack in a loop or as a load test, and never type real data into it.

## Run it

```
sh ci/run-gate.sh
```

The first run downloads Playwright's browsers. To use an installed Chromium instead:

```
PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1 sh ci/run-gate.sh -Dbrowser.path=/usr/bin/chromium
```

## Break it

A gate that has never failed has not been tested. The faults change only what your own browser sees.

| Command | Simulates | Stopped by |
| --- | --- | --- |
| `sh ci/run-gate.sh -Dexpected.version=4.0` | The wrong build | S01, stage 1 |
| `sh ci/run-gate.sh -Dfault=down` | Product service down | S02, stage 1 |
| `sh ci/run-gate.sh -Dfault=lost-save` | "Thank you", but nothing saved | S07, stage 2 |
| `sh ci/run-gate.sh -Dfault=price` | Wrong prices | S08, stage 2 |
| `sh ci/run-gate.sh -Dfault=flaky` | First sign-in fails | S03, unless you add `-Dsurefire.rerunFailingTestsCount=1` |

## Where to look

| Decision | File |
| --- | --- |
| Scenarios in feature folders, selected by tag | `features/` |
| Two stages | `.gitlab-ci.yml` |
| Trigger from the deployment project | `ci/deploy-project.gitlab-ci.yml` |
| Did enough scenarios run? | `ci/check-ran.sh` |
| Hook order, trace, screenshot | `support/SanityHooks.java` |
| One context per scenario | `support/TestContext.java` |
| Sign-in state in memory | `support/SignedInState.java` |
| Business assertions | `steps/JourneySteps.java` |

S06 is in quarantine and flaky on purpose. Lesson 9 asks you to fix it.

## After moving or renaming a feature file

Run `mvn clean` once. Maven leaves the old copy in `target/`, so the scenario runs twice. `ci/run-gate.sh` does this for you.

## If a test fails and you changed nothing

The shop is not ours. A new version (`expected.version`), new prices, a changed demo password or sold-out products will fail the pack. Classify it as in lesson 14 before you touch the test.

The GitLab files follow GitLab's CI schema, but nobody has run them on a GitLab server yet.

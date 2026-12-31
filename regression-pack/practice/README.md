# Practice project: a regression pack, its selection and its pipeline

24 scenarios in eight areas against a public demo shop, [Practice Software Testing](https://github.com/testsmith-io/practice-software-testing). One is an outline with two examples, so a whole run counts 25.

Stack: Playwright 1.66.1, Cucumber 7.34.9, JUnit 5.14.5, PicoContainer, Maven, Java 17 or newer. The scripts need Python 3.9 or newer and no packages.

**Be a good guest.** The shop is shared.

- Two browsers at most. No loops, no load.
- Never sign in with a wrong password. The shop with bugs locks the account for everyone.
- No scenario places an order, sends a message or changes the account. Keep it that way.
- Do not try the documented security defects.
- The shop's licence allows viewing and private, non-commercial use. Do not copy its code or images.

## Run it

```
python3 scripts/select_run.py tickets/current.json          # choose only, no browser
sh scripts/run_regression.sh tickets/current.json           # choose, run and check
sh scripts/run_regression.sh whole "try the whole pack"     # the whole pack
SHOP=with-bugs sh scripts/run_regression.sh tickets/current.json
python3 -m unittest discover -s scripts/tests               # test the scripts
```

The first run downloads Playwright's browsers. To use an installed Chromium, set this once per terminal. On the Raspberry Pi:

```
export PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1 BROWSER_PATH=/usr/bin/chromium
export MVN=~/.sdkman/candidates/maven/3.9.14/bin/mvn
```

## The scripts

| Script | What it does |
| --- | --- |
| `scripts/read_pack.py` | Lists all scenarios and their tags |
| `scripts/select_run.py` | Ticket in, run out: areas, reason, expected number |
| `scripts/check_run.py` | The gate: fails if too few or too many ran |
| `scripts/run_regression.sh` | Select, run, check. The pipeline calls only this |
| `CheckShop.java` | Called first by `run_regression.sh`: does the shop answer? If not, exit code 3 and no scenario runs |
| `scripts/compare_runs.py` | What did the selected run miss? |
| `scripts/propose_cuts.py` | Flags cut candidates in the 60-row inventory. Deletes nothing |
| `scripts/check_cuts.py` | Every approved cut needs a name, a reason and a date |
| `scripts/list_scenarios.py` | From the sanity course: inventory from a Cucumber dry-run |

## The files a person edits

| File | Who |
| --- | --- |
| `areas.csv` | The owner of the area map. Replace `[name]` |
| `tickets/current.json` | Everyone who opens a pull request. The key must be part of the branch name |
| `cuts/approved-cuts.csv` | The person who approves cuts |
| `triage/my-triage.csv` | You, in lesson 12. Start from `template.csv` |

`inventory/` holds the 60 synthetic scenarios of the sanity course. `checks.csv` is new: what the last check of each scenario proves.

## Results to expect

| Command | Normal shop | Shop with bugs |
| --- | --- | --- |
| Whole pack | 25 passed | 12 passed, 13 failed |
| `tickets/current.json` | 11 passed | 5 passed, 6 failed |

Measured on 31 December 2026. One of the failures on the shop with bugs is the fault of the test (R09). Lesson 12 asks you to find out why.

## The pipeline

GitHub reads workflows only from `.github/workflows/` in the root of a repository. So copy the **content** of this folder into a new **private** repository of your own.

| Workflow | When | What |
| --- | --- | --- |
| `regression-run.yml` | Pull request to main | The ticket's areas plus the core, on the shop with bugs |
| `whole-pack.yml` | Push to main, or by hand before a release | The whole pack, on the normal shop |

The sample pull request is **meant to be red**, because its "build" is the shop with bugs. Name the branch `feature/SHOP-214-cart-table`. With another name the whole pack runs, and the log says why.

The jobs need your own runner, because the shop refuses GitHub's machines: see [runner/README.md](runner/README.md). **Never use it with a public repository.**

All three moments ran on GitHub on 31 December 2026: push to main (25 passed), the sample pull request (5 passed, 6 failed, as planned) and a manual release run (25 passed).

## If a test fails and you changed nothing

The shop is not ours. New prices, sold-out products, a changed or locked demo account, or a new version will fail the pack. Classify it as in lesson 12 before you touch the test.

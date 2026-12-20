# Practice project

One folder per lesson. The tests fail until you write the code.

Stack: Python 3.13, uv, pytest 9.2, requests 2.34.

## Run it

```
uv sync
uv run pytest lesson01
```

Run one lesson at a time. `uv run pytest` runs all of them, so lessons you have not done yet show as failed.

## What to change

| Lesson | You write | Done when you see |
| --- | --- | --- |
| 01 | `status.py` | 4 passed |
| 02 | `results.py` | 3 passed |
| 03 | `cases.py` | 4 passed |
| 04 | `answer.py` | 4 passed |
| 05 | `textkit/__init__.py`, `textkit/clean.py` | 3 passed |
| 06 | `env_info.py` | 3 passed |
| 07 | `ports.py` | 3 passed |
| 08 | `case_files.py` | 2 passed |
| 09 | `client.py` | 4 passed |
| 10 | `test_scoring.py`, then the bug in `scoring.py` | all passed, after one failure |
| 11 | `conftest.py` | 4 passed |
| 12 | `test_answers.py`, and in `practice/`: `pyproject.toml`, `.gitlab-ci.yml` | 5 passed |

Lesson 9 starts a small server on this machine. No exercise needs the internet, only the first `uv sync` does.

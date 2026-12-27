# Test automation courses

Four short courses for test engineers, published at **https://mattkari.github.io/lessons**.
This repository holds the course pages and the runnable practice exercises.

| Course | Lessons | Live | Practice |
|---|---|---|---|
| Coding standards for Playwright for Java | 12 | [open](https://mattkari.github.io/lessons/playwright-java-standards/index.html) | `playwright-java-standards/practice` (Maven, Playwright for Java, Cucumber 7 on JUnit 5, PicoContainer) |
| Testing LLM applications with Promptfoo | 10 | [open](https://mattkari.github.io/lessons/promptfoo-llm-evals/index.html) | `promptfoo-llm-evals/practice` (Promptfoo YAML configs, free local models via Ollama) |
| Python for Java testers | 12 | [open](https://mattkari.github.io/lessons/python-for-java-testers/index.html) | `python-for-java-testers/practice` (uv project with pytest) |
| Designing a SIT sanity pack | 17 | [open](https://mattkari.github.io/lessons/sit-sanity-pack/index.html) | `sit-sanity-pack/practice` (two-stage Playwright for Java gate, plus a synthetic suite inventory) |

## Running the practice

**Playwright for Java** (Java 17+ and Maven):

    cd playwright-java-standards/practice && mvn test

**Promptfoo** (Node.js 20+ and [Ollama](https://ollama.com) with the model named in each config):

    cd promptfoo-llm-evals/practice/lesson-01 && npx promptfoo@latest eval

Lesson 10 runs the red team scan through `run.sh`, which keeps attack generation on your machine.
Some lessons fail tests on purpose; each lesson explains why.

**Python** ([uv](https://docs.astral.sh/uv/)):

    cd python-for-java-testers/practice && uv run pytest lesson01

The Python exercises fail until you solve them. That is the point of the exercise.

**SIT sanity pack** (Java 17+ and Maven):

    cd sit-sanity-pack/practice && sh ci/run-gate.sh

It runs against a public demo shop, so do not run it in a loop. `inventory/` holds the selection exercise (Python 3, no packages).

## How the courses were made

Each course was drafted with Claude Code's `/teach` skill and reviewed by me, Matt Karimov.
Every rule and claim links to the official source it comes from (playwright.dev, Cucumber, JUnit,
Google Java Style Guide, promptfoo.dev, OWASP GenAI, docs.python.org, pytest and others), and the
links were checked before publishing. Where a lesson gives a view without an official source, it
says so.

Known limits: the GitLab CI examples have not been run on a GitLab server, and the Java side-by-side
snippets in the Python course were not compiled.

The pages are plain HTML, so there is nothing to build: open `index.html` in any course folder.

## Licence

The SIT sanity pack course (`sit-sanity-pack/`) is open source under the [MIT licence](sit-sanity-pack/LICENSE). It also has [its own repository](https://github.com/mattkari/sit-sanity-pack).

Everything else: © 2026 Matt Karimov. All rights reserved.

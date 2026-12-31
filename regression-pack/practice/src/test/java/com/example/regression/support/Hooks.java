package com.example.regression.support;

import com.microsoft.playwright.Tracing;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import java.nio.file.Path;

/** Before hooks run from the lowest order up. After hooks run from the highest order down. */
public class Hooks {
  private final TestContext test;

  public Hooks(TestContext test) {
    this.test = test;
  }

  @Before(order = 10)
  public void openContext() {
    test.open();
    test.browserContext()
        .tracing()
        .start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
  }

  @After(order = 20000)
  public void keepEvidenceOfFailure(Scenario scenario) {
    if (test.browserContext() == null) {
      return; // the context could not be opened, so there is nothing to save
    }
    if (!scenario.isFailed()) {
      test.browserContext().tracing().stop();
      return;
    }
    if (test.hasPage()) {
      scenario.attach(test.page().screenshot(), "image/png", "page at failure");
    }
    String id = scenario.getId().replaceAll("[^A-Za-z0-9-]", "_");
    Path trace = Path.of("target", "traces", id + ".zip");
    test.browserContext().tracing().stop(new Tracing.StopOptions().setPath(trace));
    scenario.log("Trace: " + trace);
  }

  @After(order = 10)
  public void closeContext() {
    test.close();
  }

  @AfterAll
  public static void closeBrowsers() {
    Browsers.closeAll();
  }
}

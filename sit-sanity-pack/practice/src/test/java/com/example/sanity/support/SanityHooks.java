package com.example.sanity.support;

import com.microsoft.playwright.Tracing;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import java.nio.file.Path;

/** Before hooks run from the lowest order up. After hooks run from the highest order down. */
public class SanityHooks {
  private final TestContext test;

  public SanityHooks(TestContext test) {
    this.test = test;
  }

  @Before(value = "@sanity and not @signed-in", order = 10)
  public void openVisitorContext() {
    test.open(null);
  }

  @Before(value = "@sanity and @signed-in", order = 10)
  public void openSignedInContext() {
    test.open(SignedInState.get());
  }

  @Before(value = "@sanity", order = 15)
  public void injectFault() {
    Faults.inject(test.browserContext());
  }

  // The context exists, but no page is open yet.
  @Before(value = "@sanity", order = 20)
  public void startTrace() {
    test.browserContext()
        .tracing()
        .start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
  }

  // Runs before closeContext, because After hooks run from high to low.
  @After(value = "@sanity", order = 20000)
  public void keepEvidenceOfFailure(Scenario scenario) {
    if (test.browserContext() == null) {
      return; // the context could not be opened, so there is nothing to save
    }
    if (!scenario.isFailed()) {
      test.browserContext().tracing().stop();
      return;
    }
    // The screenshot shows up in the Cucumber report, so nobody has to open a trace first.
    if (test.hasPage()) {
      scenario.attach(test.page().screenshot(), "image/png", "page at failure");
    }
    String id = scenario.getId().replaceAll("[^A-Za-z0-9-]", "_");
    Path trace = Path.of("target", "traces", id + ".zip");
    test.browserContext().tracing().stop(new Tracing.StopOptions().setPath(trace));
    scenario.log("Trace: " + trace);
    test.problems().forEach(problem -> scenario.log("Seen: " + problem));
  }

  @After(value = "@sanity", order = 10)
  public void closeContext() {
    test.close();
  }

  @AfterAll
  public static void closeBrowsers() {
    Browsers.closeAll();
  }
}

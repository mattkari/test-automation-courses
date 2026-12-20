package com.example.shop.support;

import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Scenario;
import java.nio.file.Path;
import java.util.UUID;

public class BrowserHooks {
  private final ScenarioBrowser browser;

  public BrowserHooks(ScenarioBrowser browser) {
    this.browser = browser;
  }

  @After
  public void keepEvidenceOfFailure(Scenario scenario) {
    if (scenario.isFailed()) {
      Path trace = Path.of("target", "traces", UUID.randomUUID() + ".zip");
      browser.saveTrace(trace);
      scenario.log("Trace: " + trace);
      scenario.attach(browser.page().screenshot(), "image/png", "page at failure");
    }
  }

  @AfterAll
  public static void closeBrowsers() {
    Browsers.closeAll();
  }
}

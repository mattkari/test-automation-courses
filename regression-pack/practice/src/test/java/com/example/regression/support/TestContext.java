package com.example.regression.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;

/**
 * The BrowserContext and Page of one scenario. PicoContainer creates one TestContext per scenario
 * and gives the same object to every hook, step class and Page Object that asks for it.
 */
public class TestContext {
  private BrowserContext browserContext;
  private Page page;

  void open() {
    browserContext =
        Browsers.forThisThread()
            .newContext(
                new Browser.NewContextOptions().setViewportSize(1280, 900).setLocale("en-GB"));
  }

  BrowserContext browserContext() {
    return browserContext;
  }

  /** The page opens on first use. */
  public Page page() {
    if (page == null) {
      page = browserContext.newPage();
    }
    return page;
  }

  /** Opens a page of the shop under test, for example "/contact". */
  public void open(String path) {
    page().navigate(Settings.url(path));
  }

  boolean hasPage() {
    return page != null;
  }

  void close() {
    if (browserContext != null) {
      browserContext.close();
    }
  }
}

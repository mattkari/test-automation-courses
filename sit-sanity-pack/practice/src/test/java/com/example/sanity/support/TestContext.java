package com.example.sanity.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The BrowserContext and Page of one scenario. PicoContainer creates one TestContext per scenario
 * and gives the same object to every hook, step class and Page Object that asks for it.
 */
public class TestContext {
  private final List<String> problems = new CopyOnWriteArrayList<>();
  private BrowserContext browserContext;
  private Page page;

  void open(String storageState) {
    Browser.NewContextOptions options =
        new Browser.NewContextOptions().setViewportSize(1280, 900).setLocale("en-GB");
    if (storageState != null) {
      options.setStorageState(storageState);
    }
    browserContext = Browsers.forThisThread().newContext(options);
    browserContext.onResponse(
        response -> {
          if (response.status() >= 500 && isOurs(response.url())) {
            problems.add(response.status() + " from " + response.url());
          }
        });
    browserContext.onConsoleMessage(
        message -> {
          if (message.type().equals("error") && !isExpected(message.text(), message.location())) {
            problems.add("console: " + message.text());
          }
        });
  }

  public BrowserContext browserContext() {
    return browserContext;
  }

  /** The page opens on first use, after every Before hook has run. */
  public Page page() {
    if (page == null) {
      page = browserContext.newPage();
    }
    return page;
  }

  boolean hasPage() {
    return page != null;
  }

  /** Server errors and unexpected console errors seen so far. */
  public List<String> problems() {
    return List.copyOf(problems);
  }

  void close() {
    if (browserContext != null) {
      browserContext.close();
    }
  }

  private static boolean isOurs(String url) {
    return url.startsWith(Settings.BASE_URL) || url.startsWith(Settings.API_URL);
  }

  /** The shop asks "who am I?" on every page. For a visitor the honest answer is 401. */
  private static boolean isExpected(String text, String location) {
    return location.contains("/users/me") || text.contains("{message: Unauthorized}");
  }
}

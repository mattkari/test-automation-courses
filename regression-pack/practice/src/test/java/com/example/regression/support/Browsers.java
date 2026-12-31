package com.example.regression.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import java.nio.file.Path;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** One Playwright and one Browser per thread, reused by every scenario on that thread. */
final class Browsers {
  private static final Queue<Playwright> STARTED = new ConcurrentLinkedQueue<>();
  private static final ThreadLocal<Browser> BROWSER = ThreadLocal.withInitial(Browsers::launch);

  private Browsers() {}

  static Browser forThisThread() {
    return BROWSER.get();
  }

  /** Call only after the last scenario, when no other thread uses Playwright any more. */
  static void closeAll() {
    STARTED.forEach(Playwright::close);
  }

  private static Browser launch() {
    Playwright playwright = Playwright.create();
    STARTED.add(playwright);
    // This shop calls its test IDs data-test, not Playwright's default data-testid.
    playwright.selectors().setTestIdAttribute("data-test");
    BrowserType.LaunchOptions options = new BrowserType.LaunchOptions();
    String path = System.getProperty("browser.path");
    if (path != null) {
      options.setExecutablePath(Path.of(path));
    }
    return playwright.chromium().launch(options);
  }
}

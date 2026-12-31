package com.example.regression.support;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.Response;

/**
 * Runs before the scenarios: does the shop answer, or something else? It uses the same browser as
 * the tests, because a bot check can let one client through and stop another. Exit code 3 means
 * "environment blocked".
 */
public final class CheckShop {
  private static final int BLOCKED = 3;

  private CheckShop() {}

  public static void main(String[] args) {
    // Always leave through exit: Playwright's threads would keep Maven waiting.
    try {
      System.exit(check());
    } catch (RuntimeException e) {
      e.printStackTrace();
      System.exit(1);
    }
  }

  private static int check() {
    // A browser that does not start is our problem, not the shop's. So this may throw.
    Page page = Browsers.forThisThread().newPage();
    String problem = findProblem(page);
    if (problem != null) {
      System.out.println("SHOP: BLOCKED. " + problem);
      return BLOCKED;
    }
    System.out.println("SHOP: the shop answers");
    return 0;
  }

  /** Returns null if the menu of the shop is visible, or a sentence that says what came instead. */
  private static String findProblem(Page page) {
    String status = "no answer";
    String title = "";
    try {
      Response response = page.navigate(Settings.url("/"));
      status = response == null ? "no status" : "status " + response.status();
      title = page.title();
      page.getByTestId("nav-home").waitFor();
      return null;
    } catch (PlaywrightException e) {
      String reason =
          e.getMessage().lines().filter(line -> line.contains("message=")).findFirst().orElse("");
      return "The menu did not appear: " + status + ", title \"" + title + "\". " + reason.strip();
    }
  }
}

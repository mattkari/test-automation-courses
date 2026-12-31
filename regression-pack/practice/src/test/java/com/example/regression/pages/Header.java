package com.example.regression.pages;

import com.example.regression.support.TestContext;
import com.microsoft.playwright.Locator;

/** The menu at the top of every page. */
public class Header {
  private final TestContext test;

  public Header(TestContext test) {
    this.test = test;
  }

  public void goHome() {
    test.page().getByTestId("nav-home").click();
  }

  public void openCategory(String name) {
    test.page().getByTestId("nav-categories").click();
    test.page().getByTestId("nav-" + name.toLowerCase().replace(' ', '-')).click();
  }

  /** The name of the signed-in customer. The two shops use different test IDs for this menu. */
  public Locator accountMenu() {
    return test.page()
        .getByTestId("nav-menu")
        .or(test.page().getByTestId("nav-user-menu"));
  }

  public void signOut() {
    accountMenu().click();
    test.page().getByTestId("nav-sign-out").click();
  }

  public Locator signInLink() {
    return test.page().getByTestId("nav-sign-in");
  }
}

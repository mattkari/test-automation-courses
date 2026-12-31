package com.example.regression.pages;

import com.example.regression.support.TestContext;
import com.microsoft.playwright.Locator;

/** The contact form. No test sends a valid message, so nothing is left behind in the shop. */
public class ContactPage {
  private final TestContext test;

  public ContactPage(TestContext test) {
    this.test = test;
  }

  public void open() {
    test.open("/contact");
  }

  /** Every subject except the first line, which only says "Select a subject". */
  public Locator subjects() {
    return test.page().getByTestId("subject").locator("option:not(:first-child)");
  }

  public void send(String message) {
    test.page().getByTestId("message").fill(message);
    test.page().getByTestId("contact-submit").click();
  }

  public Locator error(String text) {
    return test.page().getByText(text);
  }
}

package com.example.regression.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.regression.support.Settings;
import com.example.regression.support.TestContext;
import com.microsoft.playwright.Locator;

public class AccountPage {
  private final TestContext test;

  public AccountPage(TestContext test) {
    this.test = test;
  }

  /** Always the right password. A wrong one locks this shared account in the shop with bugs. */
  public void signIn() {
    test.open("/auth/login");
    test.page().getByTestId("email").fill(Settings.EMAIL);
    test.page().getByTestId("password").fill(Settings.PASSWORD);
    test.page().getByTestId("login-submit").click();
    assertThat(heading()).hasText("My account");
  }

  public Locator heading() {
    return test.page().getByTestId("page-title");
  }

  public Locator signInForm() {
    return test.page().getByTestId("login-submit");
  }

  public void openAccount() {
    test.open("/account");
  }

  public void openProfile() {
    test.open("/account/profile");
  }

  public Locator firstName() {
    return test.page().getByTestId("first-name");
  }

  public Locator lastName() {
    return test.page().getByTestId("last-name");
  }
}

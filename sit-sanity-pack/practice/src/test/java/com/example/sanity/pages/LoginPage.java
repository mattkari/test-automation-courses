package com.example.sanity.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.sanity.support.Settings;
import com.example.sanity.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage {
  private final TestContext test;

  public LoginPage(TestContext test) {
    this.test = test;
  }

  public void signIn(String email, String password) {
    Page page = test.page();
    page.navigate(Settings.BASE_URL + "/auth/login");
    page.getByLabel("Email address").fill(email);
    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Password")).fill(password);
    page.getByRole(
            AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login").setExact(true))
        .click();
    // Wait for the result of the login, so that saved state is never taken too early.
    assertThat(accountMenu()).isVisible();
  }

  /** The menu that carries the name of the signed-in customer. */
  public Locator accountMenu() {
    return test.page().getByTestId("nav-menu");
  }
}

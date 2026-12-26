package com.example.sanity.pages;

import com.example.sanity.support.Settings;
import com.example.sanity.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class MessagesPage {
  private final TestContext test;

  public MessagesPage(TestContext test) {
    this.test = test;
  }

  public void send(String subject, String text) {
    Page page = test.page();
    page.navigate(Settings.BASE_URL + "/contact");
    page.getByLabel("Subject").selectOption(subject);
    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Message")).fill(text);
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Send").setExact(true))
        .click();
  }

  public Locator confirmation() {
    return test.page().getByText("Thanks for your message!");
  }

  public void openList() {
    test.page().navigate(Settings.BASE_URL + "/account/messages");
  }

  /** The list shortens long messages, so look for the unique part at the start. */
  public Locator row(String startOfMessage) {
    return test.page()
        .getByRole(AriaRole.ROW)
        .filter(new Locator.FilterOptions().setHasText(startOfMessage));
  }

  public void openDetails(String startOfMessage) {
    row(startOfMessage)
        .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Details"))
        .click();
  }

  public Locator text(String text) {
    return test.page().getByText(text);
  }
}

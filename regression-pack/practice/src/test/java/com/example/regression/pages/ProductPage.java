package com.example.regression.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.regression.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class ProductPage {
  private final TestContext test;
  private final OverviewPage overview;

  public ProductPage(TestContext test, OverviewPage overview) {
    this.test = test;
    this.overview = overview;
  }

  public void open(String product) {
    overview.open();
    overview.name(product).click();
    // The product page has a price of its own, so this waits for the right page.
    assertThat(price()).isVisible();
  }

  public Locator title() {
    return test.page().getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setLevel(1));
  }

  public Locator price() {
    return test.page().getByTestId("unit-price");
  }

  public Locator quantity() {
    return test.page().getByTestId("quantity");
  }

  public void pressPlus() {
    test.page().getByTestId("increase-quantity").click();
  }

  public void pressMinus() {
    test.page().getByTestId("decrease-quantity").click();
  }

  public Locator outOfStock() {
    return test.page().getByTestId("out-of-stock");
  }

  public Locator addToCartButton() {
    return test.page().getByTestId("add-to-cart");
  }

  /** Returns the shop's answer, good or bad. Only the step decides which one is right. */
  public String addToCart(int pieces) {
    quantity().fill(String.valueOf(pieces));
    addToCartButton().click();
    // The message disappears after a few seconds, so read it now.
    Locator answer = test.page().getByRole(AriaRole.ALERT);
    assertThat(answer).isVisible();
    return answer.innerText().strip();
  }
}

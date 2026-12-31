package com.example.regression.pages;

import com.example.regression.support.TestContext;
import com.microsoft.playwright.Locator;

/** The checkout: cart, sign in, address. No test goes further, so no order is ever placed. */
public class CartPage {
  private final TestContext test;

  public CartPage(TestContext test) {
    this.test = test;
  }

  public void open() {
    test.open("/checkout");
  }

  public Locator products() {
    return test.page().getByTestId("product-title");
  }

  public Locator lineTotal() {
    return test.page().getByTestId("line-price");
  }

  public Locator total() {
    return test.page().getByTestId("cart-total");
  }

  public void changeQuantityTo(int pieces) {
    Locator quantity = test.page().getByTestId("product-quantity");
    quantity.fill(String.valueOf(pieces));
    quantity.press("Tab"); // the shop saves the number when the field loses focus
  }

  /** The button is a red cross without a name or a test ID, so CSS is the only way to find it. */
  public void remove(String product) {
    test.page()
        .locator("tr")
        .filter(new Locator.FilterOptions().setHasText(product))
        .locator("a.btn-danger")
        .click();
  }

  public void continueFromCart() {
    test.page().getByTestId("proceed-1").click();
  }

  public void continueFromSignIn() {
    test.page().getByTestId("proceed-2").click();
  }

  public Locator city() {
    return test.page().getByTestId("city");
  }
}

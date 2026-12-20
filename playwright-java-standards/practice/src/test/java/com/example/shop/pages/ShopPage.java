package com.example.shop.pages;

import com.example.shop.support.ScenarioBrowser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class ShopPage {
  private final Page page;
  private final Locator products;
  private final Locator basket;
  private final Locator nameInput;
  private final Locator placeOrderButton;
  private final Locator confirmation;

  public ShopPage(ScenarioBrowser browser) {
    page = browser.page();
    products = page.getByRole(AriaRole.LISTITEM);
    basket = page.getByTestId("basket-count");
    nameInput = page.getByLabel("Your name");
    placeOrderButton =
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Place order"));
    confirmation = page.getByRole(AriaRole.STATUS);
  }

  public void open() {
    page.navigate(ScenarioBrowser.BASE_URL);
  }

  public void addToBasket(String product) {
    products
        .filter(new Locator.FilterOptions().setHasText(product))
        .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add to basket"))
        .click();
  }

  public void placeOrder(String customerName) {
    nameInput.fill(customerName);
    placeOrderButton.click();
  }

  /** Exposed for assertions only. */
  public Locator basket() {
    return basket;
  }

  /** Exposed for assertions only. */
  public Locator confirmation() {
    return confirmation;
  }
}

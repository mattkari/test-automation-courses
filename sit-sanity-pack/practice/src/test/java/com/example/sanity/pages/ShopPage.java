package com.example.sanity.pages;

import com.example.sanity.support.Settings;
import com.example.sanity.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import java.util.regex.Pattern;

/** Landing page, search, product page and cart. */
public class ShopPage {
  private final TestContext test;

  public ShopPage(TestContext test) {
    this.test = test;
  }

  public void open() {
    test.page().navigate(Settings.BASE_URL);
  }

  /** One card per product. The test ID is "product-" and the 26 characters of the product ID. */
  public Locator products() {
    return test.page().getByTestId(Pattern.compile("^product-[0-9A-Z]{26}$"));
  }

  public Locator product(String name) {
    Locator exactName =
        test.page()
            .getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(name).setExact(true));
    return products().filter(new Locator.FilterOptions().setHas(exactName));
  }

  /** Reads the page once, so call it only after the products are visible. */
  public boolean isInStock(String name) {
    return product(name).filter(new Locator.FilterOptions().setHasNotText("Out of stock")).count()
        == 1;
  }

  public void search(String text) {
    Page page = test.page();
    page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Search")).fill(text);
    page.getByRole(
            AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search").setExact(true))
        .click();
  }

  public void addToCart(String product, int quantity) {
    Page page = test.page();
    product(product).click();
    page.getByRole(AriaRole.SPINBUTTON, new Page.GetByRoleOptions().setName("Quantity"))
        .fill(String.valueOf(quantity));
    // The page moves on before the cart is stored, so wait for the server's answer.
    page.waitForResponse(
        response -> response.url().contains("/carts/") && response.ok(),
        () ->
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add to cart"))
                .click());
  }

  public void openCart() {
    test.page().navigate(Settings.BASE_URL + "/checkout");
  }

  public Locator unitPrice() {
    return test.page().getByTestId("product-price");
  }

  public Locator cartTotal() {
    return test.page().getByTestId("cart-total");
  }
}

package com.example.regression.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.regression.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** The list of products: overview, search, sorting and filters. */
public class OverviewPage {
  private final TestContext test;

  public OverviewPage(TestContext test) {
    this.test = test;
  }

  public void open() {
    test.open("/");
    assertThat(names().first()).isVisible();
  }

  public Page currentPage() {
    return test.page();
  }

  public Locator names() {
    return test.page().getByTestId("product-name");
  }

  public Locator name(String product) {
    return names()
        .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^\\s*" + product + "\\s*$")));
  }

  /** The whole card of one product, so that its price and its stock can be read. */
  public Locator card(String product) {
    return test.page().locator("a.card").filter(new Locator.FilterOptions().setHas(name(product)));
  }

  /** Reads the page once, so call it only after the products are visible. */
  public boolean isInStock(String product) {
    return card(product)
            .filter(new Locator.FilterOptions().setHasNotText("Out of stock"))
            .count()
        == 1;
  }

  public Locator heading() {
    return test.page().getByTestId("page-title");
  }

  public void search(String text) {
    test.page().getByTestId("search-query").fill(text);
    test.page().getByTestId("search-submit").click();
  }

  public Locator message(String text) {
    return test.page().getByText(text);
  }

  /** Chooses by the text the customer reads, not by the hidden value. */
  public void sortBy(String visibleText) {
    test.page().getByTestId("sort").selectOption(new SelectOption().setLabel(visibleText));
  }

  public void showOnlyCategory(String category) {
    test.page()
        .locator("label")
        .filter(new Locator.FilterOptions().setHas(test.page().locator("[name=category_id]")))
        .filter(
            new Locator.FilterOptions().setHasText(Pattern.compile("^\\s*" + category + "\\s*$")))
        .click();
  }

  /** The upper end of the price slider moves 20 dollars with each PageDown. */
  public void limitPriceTo(int dollars) {
    Locator upperEnd = test.page().getByRole(AriaRole.SLIDER).nth(1);
    upperEnd.focus();
    for (int limit = 100; limit > dollars; limit -= 20) {
      upperEnd.press("PageDown");
    }
    assertThat(upperEnd).hasAttribute("aria-valuenow", String.valueOf(dollars));
  }

  public List<BigDecimal> prices() {
    return test.page().getByTestId("product-price").allInnerTexts().stream()
        .map(text -> new BigDecimal(text.replaceAll("[^0-9.]", "")))
        .toList();
  }

  /**
   * Waits until the list of prices is as wanted, then returns it. If that never happens, it returns
   * the last list, so that the assertion can show the wrong prices.
   */
  public List<BigDecimal> pricesOnce(Predicate<List<BigDecimal>> asWanted) {
    try {
      test.page()
          .waitForCondition(
              () -> asWanted.test(prices()), new Page.WaitForConditionOptions().setTimeout(5000));
    } catch (TimeoutError stillWrong) {
      // The step compares the list and reports it.
    }
    return prices();
  }
}

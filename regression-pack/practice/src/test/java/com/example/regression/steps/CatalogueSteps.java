package com.example.regression.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.example.regression.pages.Header;
import com.example.regression.pages.OverviewPage;
import com.example.regression.support.Settings;
import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/** Navigation, search and catalogue: everything that shows a list of products. */
public class CatalogueSteps {
  private final OverviewPage overview;
  private final Header header;

  public CatalogueSteps(OverviewPage overview, Header header) {
    this.overview = overview;
    this.header = header;
  }

  @Given("I am on the product overview")
  public void openOverview() {
    overview.open();
  }

  @When("I follow the Home link")
  public void followHomeLink() {
    header.goHome();
  }

  @Then("I see the product overview")
  public void checkOverview() {
    assertThat(overview.currentPage()).hasURL(Settings.url("/")); // names the wrong page, if it is one
    assertThat(overview.names().first()).isVisible();
  }

  @When("I choose the category {string} in the menu")
  public void chooseCategory(String category) {
    header.openCategory(category);
  }

  @Then("the page shows the category {string} with {string}")
  public void checkCategory(String category, String product) {
    assertThat(overview.heading()).hasText("Category: " + category);
    assertThat(overview.name(product)).isVisible();
  }

  @When("I search for {string}")
  public void search(String text) {
    overview.open();
    overview.search(text);
    assertThat(overview.message("Searched for: " + text)).isVisible();
  }

  @Then("{string} is among the results")
  public void checkAmongResults(String product) {
    assertThat(overview.name(product)).isVisible();
  }

  @Then("{string} is the only result")
  public void checkOnlyResult(String product) {
    assertThat(overview.names()).hasText(new String[] {product});
  }

  @Then("the shop says that it found nothing for {string}")
  public void checkNothingFound(String text) {
    assertThat(overview.message("0 products found for '" + text + "'")).isVisible();
    assertThat(overview.names()).hasCount(0);
  }

  @When("I sort by {string}")
  public void sort(String choice) {
    overview.sortBy(choice);
  }

  @Then("the prices go up")
  public void checkPricesGoUp() {
    checkOrder(Comparator.naturalOrder());
  }

  @Then("the prices go down")
  public void checkPricesGoDown() {
    checkOrder(Comparator.reverseOrder());
  }

  private void checkOrder(Comparator<BigDecimal> order) {
    List<BigDecimal> shown =
        overview.pricesOnce(prices -> !prices.isEmpty() && sorted(prices, order).equals(prices));
    assertFalse(shown.isEmpty(), "No products are shown");
    assertEquals(sorted(shown, order), shown, "Prices in the order the customer chose");
  }

  private static List<BigDecimal> sorted(List<BigDecimal> prices, Comparator<BigDecimal> order) {
    return prices.stream().sorted(order).toList();
  }

  @When("I show only the category {string}")
  public void showOnlyCategory(String category) {
    overview.showOnlyCategory(category);
  }

  @Then("every product has {string} in its name")
  public void checkNames(String word) {
    Pattern other = Pattern.compile("^(?!.*" + word + ")", Pattern.CASE_INSENSITIVE);
    // First wait until the other products are gone, then make sure that something is left.
    assertThat(
            overview
                .names()
                .filter(new Locator.FilterOptions().setHasText(other)))
        .hasCount(0);
    assertThat(overview.names().first()).isVisible();
  }

  @When("I set the highest price to {int} dollars")
  public void limitPrice(int dollars) {
    overview.limitPriceTo(dollars);
  }

  @Then("no product costs more than {int} dollars")
  public void checkPriceLimit(int dollars) {
    BigDecimal limit = BigDecimal.valueOf(dollars);
    List<BigDecimal> shown = overview.pricesOnce(prices -> tooHigh(prices, limit).isEmpty());
    assertFalse(shown.isEmpty(), "No products are shown");
    assertEquals(List.of(), tooHigh(shown, limit), "Prices above the limit of " + dollars);
  }

  private static List<BigDecimal> tooHigh(List<BigDecimal> prices, BigDecimal limit) {
    return prices.stream().filter(price -> price.compareTo(limit) > 0).toList();
  }
}

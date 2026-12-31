package com.example.regression.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.regression.pages.CartPage;
import com.example.regression.pages.OverviewPage;
import com.example.regression.pages.ProductPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;

/** Product page, cart and checkout. */
public class ShoppingSteps {
  private final OverviewPage overview;
  private final ProductPage productPage;
  private final CartPage cart;
  private Map<String, String> chosen; // the row of the table whose product is in stock
  private String answer; // what the shop said after "Add to cart"

  public ShoppingSteps(OverviewPage overview, ProductPage productPage, CartPage cart) {
    this.overview = overview;
    this.productPage = productPage;
    this.cart = cart;
  }

  @When("I open the product {string}")
  public void openProduct(String product) {
    productPage.open(product);
  }

  @Then("I see {string} for {string}")
  public void checkProduct(String product, String price) {
    assertThat(productPage.title()).hasText(product);
    assertThat(productPage.price()).hasText(price);
  }

  @When("I press plus twice and minus once")
  public void pressPlusAndMinus() {
    productPage.pressPlus();
    productPage.pressPlus();
    productPage.pressMinus();
  }

  @Then("the quantity is {int}")
  public void checkQuantity(int pieces) {
    assertThat(productPage.quantity()).hasValue(String.valueOf(pieces));
  }

  @Then("the product is marked as out of stock")
  public void checkOutOfStock() {
    assertThat(productPage.outOfStock()).hasText("Out of stock");
  }

  @Then("it cannot be added to the cart")
  public void checkCannotBuy() {
    assertThat(productPage.addToCartButton()).isDisabled();
  }

  @Given("one of these products is in stock:")
  public void findProductInStock(List<Map<String, String>> table) {
    overview.open();
    chosen =
        table.stream()
            .filter(row -> overview.isInStock(row.get("product")))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Test data: no listed product is in stock"));
  }

  @When("I add {int} piece(s) to the cart")
  public void addToCart(int pieces) {
    productPage.open(chosen.get("product"));
    answer = productPage.addToCart(pieces);
  }

  @Then("the shop says {string}")
  public void checkAnswer(String text) {
    assertEquals(text, answer, "The shop's answer");
  }

  @When("I open the cart")
  public void openCart() {
    cart.open();
    assertThat(cart.products()).hasText(chosen.get("product"));
  }

  @Then("the cart total is the {string}")
  public void checkCartTotal(String column) {
    assertThat(cart.total()).hasText(chosen.get(column));
  }

  @Then("the line total is the {string}")
  public void checkLineTotal(String column) {
    assertThat(cart.lineTotal()).hasText(chosen.get(column));
  }

  @When("I change the quantity to {int}")
  public void changeQuantity(int pieces) {
    cart.changeQuantityTo(pieces);
  }

  @When("I remove the product")
  public void removeProduct() {
    cart.remove(chosen.get("product"));
  }

  @Then("the cart is empty")
  public void checkCartIsEmpty() {
    assertThat(cart.products()).hasCount(0);
  }

  @When("I continue to the next step")
  public void continueToNextStep() {
    cart.continueFromCart();
  }

  @When("I continue to the address")
  public void continueToAddress() {
    cart.continueFromCart();
    cart.continueFromSignIn();
  }

  @Then("I cannot enter an address yet")
  public void checkNoAddress() {
    assertThat(cart.city()).isHidden();
  }

  // Other visitors can edit this shared account, so the test does not expect one exact city.
  @Then("the address already has a city")
  public void checkCity() {
    assertThat(cart.city()).isVisible();
    assertThat(cart.city()).not().hasValue("");
  }
}

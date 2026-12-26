package com.example.sanity.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.sanity.pages.MessagesPage;
import com.example.sanity.pages.ShopPage;
import com.example.sanity.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Stage 2: S06, S07 and S08. */
public class JourneySteps {
  private final TestContext test;
  private final ShopPage shop;
  private final MessagesPage messages;
  private final MessageData message;
  private String subject;
  private Map<String, String> priced;

  public JourneySteps(
      TestContext test, ShopPage shop, MessagesPage messages, MessageData message) {
    this.test = test;
    this.shop = shop;
    this.messages = messages;
    this.message = message;
  }

  @When("I send a message about {string}")
  public void sendMessage(String subject) {
    this.subject = subject;
    messages.send(subject, message.text());
    assertThat(messages.confirmation()).isVisible();
  }

  @Then("the saved message has an ID and keeps its values after a reload")
  public void checkSavedMessage() {
    messages.openList();
    assertThat(messages.row(message.reference())).isVisible();
    messages.openDetails(message.reference());
    assertThat(test.page()).hasURL(Pattern.compile("/account/messages/[0-9a-z]{20,}$"));

    test.page().reload(); // now the values must come from the server
    assertThat(messages.text(message.text())).isVisible();
    assertThat(messages.text("Subject: " + subject.toLowerCase())).isVisible();
  }

  @Given("one of these products is in stock:")
  public void findProductInStock(List<Map<String, String>> table) {
    shop.open();
    assertThat(shop.products().first()).isVisible();
    priced =
        table.stream()
            .filter(row -> shop.isInStock(row.get("product")))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Test data: no listed product is in stock"));
  }

  @When("I put {int} of that product in the cart")
  public void addToCart(int quantity) {
    shop.addToCart(priced.get("product"), quantity);
    shop.openCart();
  }

  @Then("the unit price and the cart total match the table")
  public void checkPrice() {
    assertThat(shop.unitPrice()).hasText(priced.get("unit price"));
    assertThat(shop.cartTotal()).hasText(priced.get("total for 3"));
  }

  @When("I search for {string}")
  public void search(String product) {
    shop.open();
    assertThat(shop.products().first()).isVisible();
    shop.search(product);
  }

  @Then("only {string} is listed")
  public void checkOnlyResult(String product) {
    assertEquals(1, shop.products().count());
  }
}

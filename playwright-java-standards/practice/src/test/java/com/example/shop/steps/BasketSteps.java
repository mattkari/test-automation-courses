package com.example.shop.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.shop.pages.ShopPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class BasketSteps {
  private final ShopPage shopPage;

  public BasketSteps(ShopPage shopPage) {
    this.shopPage = shopPage;
  }

  @Given("a customer is in the shop")
  public void openShop() {
    shopPage.open();
  }

  @When("the customer adds {string} to the basket")
  public void addToBasket(String product) {
    shopPage.addToBasket(product);
  }

  @Then("the basket contains {int} item(s)")
  public void checkBasketCount(int expected) {
    assertThat(shopPage.basket()).hasText(String.valueOf(expected));
  }
}

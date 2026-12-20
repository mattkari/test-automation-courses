package com.example.shop.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.shop.pages.ShopPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class OrderSteps {
  private final ShopPage shopPage;
  private final CustomerData customer;

  public OrderSteps(ShopPage shopPage, CustomerData customer) {
    this.shopPage = shopPage;
    this.customer = customer;
  }

  @When("the customer places the order")
  public void placeOrder() {
    shopPage.placeOrder(customer.name());
  }

  @Then("the order is confirmed for that customer")
  public void checkConfirmation() {
    assertThat(shopPage.confirmation()).hasText("Order placed for " + customer.name());
  }
}

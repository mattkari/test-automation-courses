package com.example.sanity.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.sanity.pages.LoginPage;
import com.example.sanity.pages.ShopPage;
import com.example.sanity.support.Settings;
import com.example.sanity.support.TestContext;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;

/** Stage 1: S01, S02 and S03. */
public class DeploymentSteps {
  private final TestContext test;
  private final ShopPage shop;
  private final LoginPage login;

  public DeploymentSteps(TestContext test, ShopPage shop, LoginPage login) {
    this.test = test;
    this.shop = shop;
    this.login = login;
  }

  @Then("the deployed version is the expected version")
  public void checkVersion() {
    // Front end and API are deployed separately, so check both.
    APIResponse status = test.browserContext().request().get(Settings.API_URL + "/status");
    assertThat(status).isOK();
    String deployed =
        JsonParser.parseString(status.text()).getAsJsonObject().get("version").getAsString();
    assertEquals(Settings.EXPECTED_VERSION, deployed, "API version");

    shop.open();
    assertThat(test.page())
        .hasTitle("Practice Software Testing - Toolshop - v" + Settings.EXPECTED_VERSION);
  }

  @When("I open the landing page")
  public void openLandingPage() {
    shop.open();
  }

  @Then("the landing page shows products")
  public void checkProducts() {
    assertThat(shop.products().first()).isVisible();
  }

  @Then("no server errors or unexpected console errors occurred")
  public void checkNoProblems() {
    assertEquals(List.of(), test.problems());
  }

  @When("I sign in through the login page")
  public void signIn() {
    login.signIn(Settings.EMAIL, Settings.PASSWORD);
  }

  @Then("I am signed in as the expected customer")
  public void checkCustomer() {
    assertThat(login.accountMenu()).hasText(Settings.CUSTOMER_NAME);
  }
}

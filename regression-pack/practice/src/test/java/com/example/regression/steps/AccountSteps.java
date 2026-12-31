package com.example.regression.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.regression.pages.AccountPage;
import com.example.regression.pages.ContactPage;
import com.example.regression.pages.Header;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;

/** Account and contact form. */
public class AccountSteps {
  private final AccountPage account;
  private final ContactPage contact;
  private final Header header;

  public AccountSteps(AccountPage account, ContactPage contact, Header header) {
    this.account = account;
    this.contact = contact;
    this.header = header;
  }

  @When("I sign in as a customer")
  public void signIn() {
    account.signIn();
  }

  @Then("the menu shows the name {string}")
  public void checkName(String name) {
    assertThat(header.accountMenu()).hasText(name);
  }

  @When("I sign out")
  public void signOut() {
    header.signOut();
    assertThat(header.signInLink()).isVisible();
  }

  @When("I open the account page")
  public void openAccount() {
    account.openAccount();
  }

  @Then("I am asked to sign in")
  public void checkSignInForm() {
    assertThat(account.signInForm()).isVisible();
  }

  @When("I open my profile")
  public void openProfile() {
    account.openProfile();
  }

  @Then("the first name is {string} and the last name is {string}")
  public void checkProfile(String firstName, String lastName) {
    assertThat(account.firstName()).hasValue(firstName);
    assertThat(account.lastName()).hasValue(lastName);
  }

  @Given("I am on the contact page")
  public void openContactPage() {
    contact.open();
  }

  @When("I send the message {string}")
  public void sendMessage(String message) {
    contact.send(message);
  }

  @Then("the form says {string}")
  public void checkError(String text) {
    assertThat(contact.error(text)).isVisible();
  }

  @Then("I can choose from these subjects:")
  public void checkSubjects(List<String> subjects) {
    assertThat(contact.subjects()).hasText(subjects.toArray(String[]::new));
  }
}

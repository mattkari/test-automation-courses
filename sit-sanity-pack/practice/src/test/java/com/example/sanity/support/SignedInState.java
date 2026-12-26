package com.example.sanity.support;

import com.example.sanity.pages.LoginPage;

/**
 * Signs in once per test run and keeps the state in memory. Nothing is written to disk, so it
 * cannot be committed by mistake or uploaded with the CI artifacts.
 */
final class SignedInState {
  private static String state;

  private SignedInState() {}

  static synchronized String get() {
    if (state == null) {
      TestContext temporary = new TestContext();
      temporary.open(null);
      try {
        new LoginPage(temporary).signIn(Settings.EMAIL, Settings.PASSWORD);
        state = temporary.browserContext().storageState();
      } finally {
        temporary.close();
      }
    }
    return state;
  }
}

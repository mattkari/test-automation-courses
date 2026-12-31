package com.example.regression.support;

/** The shop under test, and the public demo account. Choose the shop with -Dshop=with-bugs. */
public final class Settings {
  private static final String SHOP = System.getProperty("shop", "normal");

  // A fixed list, not a free URL: a ticket or a pull request can never send the tests elsewhere.
  // The shop with bugs is an older build, which keeps its pages behind "/#".
  private static final String BASE_URL =
      switch (SHOP) {
        case "normal" -> "https://practicesoftwaretesting.com";
        case "with-bugs" -> "https://with-bugs.practicesoftwaretesting.com/#";
        default -> throw new IllegalArgumentException("Unknown shop: " + SHOP);
      };

  // Printed in the demo shop's own README. For a real system, read these from CI secrets.
  // Never try a wrong password here: the shop with bugs locks the account for everyone.
  public static final String EMAIL = "customer@practicesoftwaretesting.com";
  public static final String PASSWORD = "welcome01";

  private Settings() {}

  public static String url(String path) {
    return BASE_URL + path;
  }
}

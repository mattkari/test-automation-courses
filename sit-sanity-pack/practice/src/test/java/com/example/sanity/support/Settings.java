package com.example.sanity.support;

/** Everything that changes between environments. Override with -Dname=value. */
public final class Settings {
  public static final String BASE_URL =
      System.getProperty("base.url", "https://practicesoftwaretesting.com");
  public static final String API_URL =
      System.getProperty("api.url", "https://api.practicesoftwaretesting.com");
  public static final String EXPECTED_VERSION = System.getProperty("expected.version", "5.0");

  // Public demo account, printed in the demo shop's own README. For a real system,
  // read these from protected CI variables and never write them in code.
  public static final String EMAIL =
      System.getProperty("user.email", "customer@practicesoftwaretesting.com");
  public static final String PASSWORD = System.getProperty("user.password", "welcome01");
  public static final String CUSTOMER_NAME = System.getProperty("user.fullname", "Jane Doe");

  private Settings() {}
}

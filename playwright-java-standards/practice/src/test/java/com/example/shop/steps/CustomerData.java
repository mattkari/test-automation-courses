package com.example.shop.steps;

import java.util.UUID;

/** Scenario-scoped test data, shared by step classes through PicoContainer. */
public class CustomerData {
  private final String name = "Customer " + UUID.randomUUID();

  public String name() {
    return name;
  }
}

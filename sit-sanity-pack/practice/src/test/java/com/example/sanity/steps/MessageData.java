package com.example.sanity.steps;

import java.util.UUID;

/** Test data for one scenario. The unique start keeps parallel runs apart. */
public class MessageData {
  private final String reference = "Sanity " + UUID.randomUUID().toString().substring(0, 13);

  public String reference() {
    return reference;
  }

  public String text() {
    return reference + " automated practice message, please ignore.";
  }
}

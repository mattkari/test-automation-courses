package com.example.sanity.support;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Route;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Simulates a broken deployment, in this browser only: -Dfault=down, lost-save, price or flaky. A
 * gate that has never been seen to fail has not been tested.
 */
final class Faults {
  private static final String FAULT = System.getProperty("fault", "none");
  private static final AtomicBoolean FAILED_ONCE = new AtomicBoolean();

  private Faults() {}

  static void inject(BrowserContext context) {
    switch (FAULT) {
      case "none" -> {}
      case "down" -> context.route(Settings.API_URL + "/products*", route -> status(route, 503));
      case "lost-save" ->
          // The shop says thank you, but nothing reaches the database.
          context.route(
              Settings.API_URL + "/messages",
              route -> {
                if (isPost(route.request())) {
                  route.fulfill(
                      new Route.FulfillOptions()
                          .setStatus(200)
                          .setHeaders(Map.of("access-control-allow-origin", "*"))
                          .setContentType("application/json")
                          .setBody("{\"id\":\"lost\",\"status\":\"NEW\"}"));
                } else {
                  route.resume();
                }
              });
      case "price" ->
          context.route(
              Settings.API_URL + "/**",
              route -> {
                var response = route.fetch();
                // Every price from the pricing service gets an extra 1 in front.
                String body = response.text().replaceAll("(\"price\":)(\\d)", "$11$2");
                route.fulfill(new Route.FulfillOptions().setResponse(response).setBody(body));
              });
      case "flaky" ->
          // The first sign-in of the run fails, so a retry passes.
          context.route(
              Settings.API_URL + "/users/login",
              route -> {
                if (isPost(route.request()) && FAILED_ONCE.compareAndSet(false, true)) {
                  status(route, 503);
                } else {
                  route.resume();
                }
              });
      default -> throw new IllegalArgumentException("Unknown fault: " + FAULT);
    }
  }

  private static boolean isPost(Request request) {
    return request.method().equals("POST");
  }

  private static void status(Route route, int status) {
    route.fulfill(
        new Route.FulfillOptions()
            .setStatus(status)
            .setHeaders(Map.of("access-control-allow-origin", "*")));
  }
}

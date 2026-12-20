package com.example.shop.support;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.Tracing;
import java.nio.file.Path;
import org.picocontainer.Disposable;

/**
 * The BrowserContext and Page of one scenario. PicoContainer creates one per scenario, gives the
 * same object to every class that asks for it, and calls {@link #dispose()} after the After hooks.
 */
public class ScenarioBrowser implements Disposable {
  public static final String BASE_URL = "http://shop.test/";

  private final BrowserContext context;
  private final Page page;

  public ScenarioBrowser() {
    context = Browsers.forThisThread().newContext();
    context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
    // The demo shop is one local file, so this project needs no server.
    context.route(
        BASE_URL + "**",
        route ->
            route.fulfill(
                new Route.FulfillOptions()
                    .setContentType("text/html")
                    .setPath(Path.of("src/test/resources/app/shop.html"))));
    page = context.newPage();
  }

  public Page page() {
    return page;
  }

  void saveTrace(Path file) {
    context.tracing().stop(new Tracing.StopOptions().setPath(file));
  }

  @Override
  public void dispose() {
    context.close();
  }
}

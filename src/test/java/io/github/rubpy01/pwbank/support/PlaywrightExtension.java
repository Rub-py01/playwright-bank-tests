package io.github.rubpy01.pwbank.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * One browser per test class (cheap), one isolated browser context per test (clean cookies and storage).
 * Tracing is always on; the trace and a screenshot are kept only when the test fails.
 */
public final class PlaywrightExtension
        implements BeforeAllCallback, AfterAllCallback, BeforeEachCallback, AfterEachCallback, ParameterResolver {

    private static final Namespace NAMESPACE = Namespace.create(PlaywrightExtension.class);
    private static final Path ARTIFACTS = Paths.get("target", "playwright-artifacts");

    @Override
    public void beforeAll(ExtensionContext context) {
        Playwright playwright = Playwright.create();
        Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(Config.headless()).setSlowMo(Config.slowMo()));
        context.getStore(NAMESPACE).put("playwright", playwright);
        context.getStore(NAMESPACE).put("browser", browser);
    }

    @Override
    public void afterAll(ExtensionContext context) {
        Browser browser = context.getStore(NAMESPACE).remove("browser", Browser.class);
        Playwright playwright = context.getStore(NAMESPACE).remove("playwright", Playwright.class);
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        Browser browser = context.getStore(NAMESPACE).get("browser", Browser.class);
        BrowserContext browserContext = browser.newContext(new Browser.NewContextOptions().setViewportSize(1280, 800));
        browserContext.setDefaultTimeout(Config.timeoutMs());
        browserContext.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        Page page = browserContext.newPage();
        context.getStore(NAMESPACE).put("browserContext", browserContext);
        context.getStore(NAMESPACE).put("page", page);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        BrowserContext browserContext = context.getStore(NAMESPACE).remove("browserContext", BrowserContext.class);
        Page page = context.getStore(NAMESPACE).remove("page", Page.class);
        if (browserContext == null) {
            return;
        }
        try {
            if (context.getExecutionException().isPresent()) {
                Files.createDirectories(ARTIFACTS);
                String name = fileName(context);
                page.screenshot(new Page.ScreenshotOptions().setPath(ARTIFACTS.resolve(name + ".png")).setFullPage(true));
                browserContext.tracing().stop(new Tracing.StopOptions().setPath(ARTIFACTS.resolve(name + ".zip")));
            } else {
                browserContext.tracing().stop();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save failure artifacts", e);
        } finally {
            browserContext.close();
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == Page.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return extensionContext.getStore(NAMESPACE).get("page", Page.class);
    }

    private static String fileName(ExtensionContext context) {
        String raw = context.getRequiredTestClass().getSimpleName() + "-"
                + context.getRequiredTestMethod().getName() + "-" + context.getDisplayName();
        return raw.replaceAll("[^A-Za-z0-9._-]+", "_");
    }
}

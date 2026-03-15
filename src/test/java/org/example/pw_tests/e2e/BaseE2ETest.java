package org.example.pw_tests.e2e;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

/**
 * BASE CLASS FOR ALL E2E TESTS
 *
 * Manages the Playwright browser lifecycle:
 * - One Browser instance shared across all tests in a class (expensive to create)
 * - A fresh BrowserContext + Page per test (isolates cookies/sessions between tests)
 *
 * Lifecycle:
 *   @BeforeAll  -> launch browser
 *   @BeforeEach -> new context + page
 *   @AfterEach  -> close context (clears session/cookies)
 *   @AfterAll   -> close browser
 *
 * Configuration via system properties (passed from Maven or IDE):
 *   -Dbase.url=http://localhost:8080   (default)
 *   -Dheadless=false                   (to watch the browser)
 */
public abstract class BaseE2ETest {

    /** Base URL of the running PW_Demo Spring Boot app. */
    protected static final String BASE_URL =
            System.getProperty("base.url", "http://localhost:8080");

    /** Whether to run the browser in headless mode (no visible window). */
    private static final boolean HEADLESS =
            Boolean.parseBoolean(System.getProperty("headless", "false"));

    // Shared across all tests in the class
    protected static Playwright playwright;
    protected static Browser browser;

    // Fresh per test — each test gets a clean session
    protected BrowserContext context;
    protected Page page;

    // ─── LIFECYCLE ────────────────────────────────

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(HEADLESS)
                        // Uncomment to slow down every action (useful for demos/debugging):
                        // .setSlowMo(500)
        );
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @BeforeEach
    void createContextAndPage() {
        context = browser.newContext();
        page = context.newPage();
    }

    @AfterEach
    void closeContext() {
        if (context != null) context.close();
    }

    // ─── HELPERS ──────────────────────────────────

    /**
     * Navigate to a path relative to the base URL.
     * Example: navigateTo("/login") -> http://localhost:8080/login
     */
    protected void navigateTo(String path) {
        page.navigate(BASE_URL + path);
    }

    /**
     * Fill the login form and submit.
     */
    protected void login(String username, String password) {
        navigateTo("/login");
        page.locator("#username").fill(username);
        page.locator("#password").fill(password);
        page.locator("#login-button").click();
    }

    /** Log in as admin (admin / admin123). */
    protected void loginAsAdmin() {
        login("admin", "admin123");
    }

    /** Log in as regular user (user / user123). */
    protected void loginAsUser() {
        login("user", "user123");
    }
}

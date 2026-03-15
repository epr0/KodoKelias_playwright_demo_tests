package org.example.pw_tests.e2e;

import org.junit.jupiter.api.*;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * NAVIGATION TESTS
 *
 * Verifies that all navbar links navigate to the correct pages
 * and that the active CSS class is applied correctly.
 *
 * Selectors used:
 *   [data-testid=navbar-brand]      — brand/logo link (navigates to /dashboard)
 *   [data-testid=nav-dashboard]     — Dashboard nav link
 *   [data-testid=nav-projects]      — Projects nav link
 *   [data-testid=nav-tasks]         — Tasks nav link
 *   [data-testid=nav-profile]       — Profile nav link
 */
@DisplayName("Navigation")
class NavigationTest extends BaseE2ETest {

    @BeforeEach
    void loginFirst() {
        loginAsAdmin();
    }

    // ──────────────────────────────────────────────
    // TC-22: Projects link
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-22: Navbar projects link works")
    void projectsNavLinkWorks() {
        page.locator("[data-testid=nav-projects]").click();

        assertThat(page).hasURL(Pattern.compile(".*/projects"));
        assertThat(page.locator("[data-testid=nav-projects]"))
                .hasClass(Pattern.compile(".*active.*"));
    }

    // ──────────────────────────────────────────────
    // TC-23: Tasks link
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-23: Navbar tasks link works")
    void tasksNavLinkWorks() {
        page.locator("[data-testid=nav-tasks]").click();

        assertThat(page).hasURL(Pattern.compile(".*/tasks"));
        assertThat(page.locator("[data-testid=nav-tasks]"))
                .hasClass(Pattern.compile(".*active.*"));
    }

    // ──────────────────────────────────────────────
    // TC-24: Profile link
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-24: Navbar profile link works")
    void profileNavLinkWorks() {
        page.locator("[data-testid=nav-profile]").click();

        assertThat(page).hasURL(Pattern.compile(".*/profile"));
    }

    // ──────────────────────────────────────────────
    // TC-25: Brand link returns to dashboard
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-25: Navbar brand link returns to dashboard")
    void brandLinkReturnsToDashboard() {
        // Navigate away first
        page.locator("[data-testid=nav-projects]").click();
        assertThat(page).hasURL(Pattern.compile(".*/projects"));

        // Click the brand/logo
        page.locator("[data-testid=navbar-brand]").click();

        assertThat(page).hasURL(BASE_URL + "/dashboard");
    }
}

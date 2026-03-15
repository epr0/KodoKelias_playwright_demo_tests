package org.example.pw_tests.e2e;

import org.junit.jupiter.api.*;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * DASHBOARD TESTS
 *
 * Verifies the dashboard page after a successful login:
 * - Statistics cards display numeric values
 * - The dashboard navbar link has the "active" CSS class
 * - Quick action buttons navigate to the correct forms
 *
 * Selectors used:
 *   #welcome-message                   — welcome greeting
 *   #total-projects                    — project count stat card
 *   #total-tasks                       — task count stat card
 *   #overdue-tasks                     — overdue count stat card
 *   [data-testid=nav-dashboard]        — dashboard navbar link
 *   [data-testid=new-project-btn]      — "New Project" quick action
 *   [data-testid=new-task-btn]         — "New Task" quick action
 */
@DisplayName("Dashboard")
class DashboardTest extends BaseE2ETest {

    @BeforeEach
    void loginFirst() {
        loginAsAdmin();
    }

    // ──────────────────────────────────────────────
    // TC-07: Stats are visible and numeric
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-07: Dashboard displays project and task statistics")
    void dashboardShowsStatistics() {
        assertThat(page.locator("#total-projects")).isVisible();
        assertThat(page.locator("#total-tasks")).isVisible();
        assertThat(page.locator("#overdue-tasks")).isVisible();

        // Each counter should contain at least one digit
        assertThat(page.locator("#total-projects")).hasText(Pattern.compile("\\d+"));
        assertThat(page.locator("#total-tasks")).hasText(Pattern.compile("\\d+"));
        assertThat(page.locator("#overdue-tasks")).hasText(Pattern.compile("\\d+"));
    }

    // ──────────────────────────────────────────────
    // TC-08: Dashboard nav link is active
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-08: Dashboard nav link has active class")
    void dashboardNavLinkIsActive() {
        assertThat(page.locator("[data-testid=nav-dashboard]"))
                .hasClass(Pattern.compile(".*active.*"));
    }

    // ──────────────────────────────────────────────
    // TC-09: New Project quick action
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-09: 'New Project' button navigates to project form")
    void newProjectButtonWorks() {
        page.locator("[data-testid=new-project-btn]").click();
        assertThat(page).hasURL(Pattern.compile(".*/projects/new"));
    }

    // ──────────────────────────────────────────────
    // TC-10: New Task quick action
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-10: 'New Task' button navigates to task form")
    void newTaskButtonWorks() {
        page.locator("[data-testid=new-task-btn]").click();
        assertThat(page).hasURL(Pattern.compile(".*/tasks/new"));
    }
}

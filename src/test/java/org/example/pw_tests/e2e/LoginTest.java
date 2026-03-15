package org.example.pw_tests.e2e;

import org.junit.jupiter.api.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * LOGIN PAGE TESTS
 *
 * Verifies the authentication flow of the PW_Demo application:
 * - Login page renders with all expected elements
 * - Valid credentials (admin & user) redirect to the dashboard
 * - Invalid credentials show an error message
 * - Logout returns to the login page
 * - Unauthenticated access is blocked by the AuthInterceptor
 *
 * Selectors used:
 *   #username                          — username text input
 *   #password                          — password input
 *   #login-button                      — form submit button
 *   #error-message                     — error alert (only rendered on failed login)
 *   #welcome-message                   — dashboard greeting (after successful login)
 *   [data-testid=test-credentials]     — test credentials info card
 *   [data-testid=credentials-table]    — credentials table inside the card
 *   [data-testid=nav-profile]          — profile link in navbar
 *   [data-testid=nav-logout]           — logout link in navbar
 */
@DisplayName("Login Page")
class LoginTest extends BaseE2ETest {

    // ──────────────────────────────────────────────
    // TC-01: Login page renders all expected elements
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-01: Login page displays all expected elements")
    void loginPageDisplaysAllElements() {
        navigateTo("/login");

        // Page title should match
        assertThat(page).hasTitle("Login - PW Demo");

        // Form inputs and submit button should be visible
        assertThat(page.locator("#username")).isVisible();
        assertThat(page.locator("#password")).isVisible();
        assertThat(page.locator("#login-button")).isVisible();

        // The test credentials helper card should be visible
        assertThat(page.locator("[data-testid=test-credentials]")).isVisible();
        assertThat(page.locator("[data-testid=credentials-table]")).isVisible();
    }

    // ──────────────────────────────────────────────
    // TC-02: Admin login succeeds
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-02: Admin can log in and reach the dashboard")
    void adminCanLogIn() {
        loginAsAdmin();

        // Should redirect to /dashboard
        assertThat(page).hasURL(BASE_URL + "/dashboard");

        // Welcome message should greet the admin by full name
        assertThat(page.locator("#welcome-message")).containsText("Admin User");

        // Navbar should show authenticated user links
        assertThat(page.locator("[data-testid=nav-profile]")).isVisible();
        assertThat(page.locator("[data-testid=nav-logout]")).isVisible();
    }

    // ──────────────────────────────────────────────
    // TC-03: Regular user login succeeds
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-03: Regular user can log in and reach the dashboard")
    void regularUserCanLogIn() {
        loginAsUser();

        assertThat(page).hasURL(BASE_URL + "/dashboard");
        assertThat(page.locator("#welcome-message")).containsText("Regular User");
    }

    // ──────────────────────────────────────────────
    // TC-04: Invalid credentials show error
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-04: Invalid credentials display an error message")
    void invalidCredentialsShowError() {
        login("admin", "wrongpassword");

        // Should remain on the login page
        assertThat(page).hasURL(BASE_URL + "/login");

        // Error message alert should be visible
        assertThat(page.locator("#error-message")).isVisible();
    }

    // ──────────────────────────────────────────────
    // TC-05: Logout works
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-05: Logout redirects user back to login page")
    void logoutRedirectsToLogin() {
        loginAsAdmin();
        assertThat(page).hasURL(BASE_URL + "/dashboard");

        // Click logout in the navbar
        page.locator("[data-testid=nav-logout]").click();

        // Should land back on the login page
        assertThat(page).hasURL(BASE_URL + "/login");
    }

    // ──────────────────────────────────────────────
    // TC-06: Unauthenticated access is blocked
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-06: Accessing /dashboard without login redirects to /login")
    void unauthenticatedAccessRedirects() {
        // Go directly to a protected page without logging in
        navigateTo("/dashboard");

        // The AuthInterceptor should redirect to /login
        assertThat(page).hasURL(BASE_URL + "/login");
    }
}

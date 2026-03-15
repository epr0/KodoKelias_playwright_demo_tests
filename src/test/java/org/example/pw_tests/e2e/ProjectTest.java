package org.example.pw_tests.e2e;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.*;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * PROJECT CRUD TESTS
 *
 * Verifies project listing, creation, editing, and deletion.
 *
 * Selectors used:
 *   #projects-table                     — main projects table
 *   #project-row-{id}                   — table row for a specific project
 *   #new-project-btn                    — "New Project" button on list page
 *   #project-form                       — the create/edit form
 *   #name                               — project name input
 *   #description                        — project description textarea
 *   #status                             — project status dropdown
 *   #save-btn                           — form submit button
 *   [data-testid=cancel-btn]            — form cancel link
 *   [data-testid=project-link-{id}]     — project name link in table
 *   [data-testid=edit-project-{id}]     — edit button per table row
 *   [data-testid=delete-project-{id}]   — delete button per table row
 *   [data-testid=edit-project-btn]      — edit button on detail page
 *   #delete-project-btn                 — delete button on detail page
 *   #project-tasks-table                — tasks table on detail page
 *   [data-testid=back-to-projects]      — back link on detail page
 */
@DisplayName("Projects")
class ProjectTest extends BaseE2ETest {

    @BeforeEach
    void loginFirst() {
        loginAsAdmin();
    }

    // ──────────────────────────────────────────────
    // TC-11: List page shows seed data
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-11: Projects list displays seeded projects")
    void projectsListShowsSeedData() {
        navigateTo("/projects");

        assertThat(page.locator("#projects-table")).isVisible();

        // All 3 seeded projects should be present
        assertThat(page.locator("#projects-table")).containsText("Website Redesign");
        assertThat(page.locator("#projects-table")).containsText("Mobile App");
        assertThat(page.locator("#projects-table")).containsText("API Migration");
    }

    // ──────────────────────────────────────────────
    // TC-12: Click project name -> detail page
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-12: Clicking a project name opens its detail page")
    void projectLinkOpensDetailPage() {
        navigateTo("/projects");

        // Click the first project's name (id=1 from seed data)
        page.locator("[data-testid=project-link-1]").click();

        assertThat(page).hasURL(Pattern.compile(".*/projects/1"));
        assertThat(page.locator("h2")).containsText("Website Redesign");
        assertThat(page.locator("#project-tasks-table")).isVisible();
    }

    // ──────────────────────────────────────────────
    // TC-13: Create a new project
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-13: Create a new project successfully")
    void createNewProject() {
        navigateTo("/projects");

        // Navigate to the form
        page.locator("#new-project-btn").click();
        assertThat(page).hasURL(Pattern.compile(".*/projects/new"));

        // Fill the form
        page.locator("#name").fill("Playwright Test Project");
        page.locator("#description").fill("Created by Playwright Java E2E test");
        page.locator("#status").selectOption("ACTIVE");

        // Submit
        page.locator("#save-btn").click();

        // Verify redirect and presence in the list
        assertThat(page).hasURL(Pattern.compile(".*/projects"));
        assertThat(page.locator("#projects-table")).containsText("Playwright Test Project");
    }

    // ──────────────────────────────────────────────
    // TC-14: Edit an existing project
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-14: Edit a project name from the list page")
    void editProject() {
        navigateTo("/projects");

        // Click edit for project id=2 (Mobile App)
        page.locator("[data-testid=edit-project-2]").click();
        assertThat(page).hasURL(Pattern.compile(".*/projects/2/edit"));

        // Change the name
        page.locator("#name").clear();
        page.locator("#name").fill("Mobile App v2");

        // Save
        page.locator("#save-btn").click();

        // Verify the updated name in the list
        assertThat(page).hasURL(Pattern.compile(".*/projects"));
        assertThat(page.locator("#projects-table")).containsText("Mobile App v2");
    }

    // ──────────────────────────────────────────────
    // TC-15: Delete a project
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-15: Delete a project from the list page")
    void deleteProject() {
        // Create a throwaway project first (don't destroy seed data)
        navigateTo("/projects/new");
        page.locator("#name").fill("To Be Deleted");
        page.locator("#status").selectOption("ON_HOLD");
        page.locator("#save-btn").click();
        assertThat(page.locator("#projects-table")).containsText("To Be Deleted");

        // Accept the browser confirm() dialog that appears on delete
        page.onDialog(dialog -> dialog.accept());

        // Locate the row by text and click its delete button
        page.locator("tr", new Page.LocatorOptions().setHasText("To Be Deleted"))
                .locator("button.btn-outline-danger")
                .click();

        // The project should be gone
        assertThat(page.locator("#projects-table")).not().containsText("To Be Deleted");
    }

    // ──────────────────────────────────────────────
    // TC-16: Cancel does not save
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-16: Cancel button navigates back without saving")
    void cancelButtonDoesNotSave() {
        navigateTo("/projects/new");

        // Fill data but don't submit
        page.locator("#name").fill("Should Not Be Saved");

        // Click cancel
        page.locator("[data-testid=cancel-btn]").click();

        // Should be back on the list with no trace of the unsaved project
        assertThat(page).hasURL(Pattern.compile(".*/projects"));
        assertThat(page.locator("#projects-table")).not().containsText("Should Not Be Saved");
    }
}

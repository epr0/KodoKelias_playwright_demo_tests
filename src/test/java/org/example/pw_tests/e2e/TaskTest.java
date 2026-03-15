package org.example.pw_tests.e2e;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import org.junit.jupiter.api.*;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TASK CRUD & FILTER TESTS
 *
 * Verifies task listing, filtering, creation, and deletion.
 *
 * Selectors used:
 *   #tasks-table                     — main tasks table
 *   #task-row-{id}                   — table row for a specific task
 *   #new-task-btn                    — "New Task" button
 *   #task-form                       — the create/edit form
 *   #title                           — task title input
 *   #description                     — task description textarea
 *   select[id="project.id"]          — project dropdown (dot in id needs attribute selector)
 *   select[id="assignedTo.id"]       — assigned user dropdown
 *   #status                          — status dropdown
 *   #priority                        — priority dropdown
 *   #dueDate                         — due date input
 *   #save-btn                        — form submit button
 *   #filter-form                     — the filter card form
 *   #search                          — search text input in filter
 *   #filter-btn                      — filter submit button
 *   [data-testid=edit-task-{id}]     — edit button per table row
 *   [data-testid=delete-task-{id}]   — delete button per table row
 */
@DisplayName("Tasks")
class TaskTest extends BaseE2ETest {

    @BeforeEach
    void loginFirst() {
        loginAsAdmin();
    }

    // ──────────────────────────────────────────────
    // TC-17: List page shows seed data
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-17: Tasks list displays seeded tasks")
    void tasksListShowsSeedData() {
        navigateTo("/tasks");

        assertThat(page.locator("#tasks-table")).isVisible();
        assertThat(page.locator("#tasks-table")).containsText("Design homepage mockup");
        assertThat(page.locator("#tasks-table")).containsText("Create login screen");
    }

    // ──────────────────────────────────────────────
    // TC-18: Filter by status
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-18: Filter tasks by status TODO")
    void filterTasksByStatus() {
        navigateTo("/tasks");

        // Use "#filter-form #status" to target the status dropdown inside the filter form
        // (avoids conflicts if another #status exists elsewhere on the page)
        page.locator("#filter-form #status").selectOption("TODO");
        page.locator("#filter-btn").click();

        // Every visible task row should contain the text "TODO"
        Locator rows = page.locator("#tasks-table tbody tr[id^=task-row]");
        int count = rows.count();
        assertTrue(count > 0, "Expected at least one TODO task in the results");

        for (int i = 0; i < count; i++) {
            assertThat(rows.nth(i)).containsText("TODO");
        }
    }

    // ──────────────────────────────────────────────
    // TC-19: Search by keyword
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-19: Search tasks by title keyword")
    void searchTasksByTitle() {
        navigateTo("/tasks");

        page.locator("#search").fill("homepage");
        page.locator("#filter-btn").click();

        assertThat(page.locator("#tasks-table")).containsText("Design homepage mockup");
    }

    // ──────────────────────────────────────────────
    // TC-20: Create a new task
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-20: Create a new task successfully")
    void createNewTask() {
        navigateTo("/tasks");

        page.locator("#new-task-btn").click();
        assertThat(page).hasURL(Pattern.compile(".*/tasks/new"));

        // Fill the form fields
        page.locator("#title").fill("Automated Test Task");
        page.locator("#description").fill("Created by Playwright Java");

        // The project dropdown id contains a dot — use an attribute selector
        page.locator("select[id='project.id']")
                .selectOption(new SelectOption().setIndex(1));

        // Assign to the first user (optional field)
        page.locator("select[id='assignedTo.id']")
                .selectOption(new SelectOption().setIndex(1));

        page.locator("#status").selectOption("TODO");
        page.locator("#priority").selectOption("HIGH");
        page.locator("#dueDate").fill("2026-12-31");

        // Submit
        page.locator("#save-btn").click();

        // Verify the new task appears in the list
        assertThat(page).hasURL(Pattern.compile(".*/tasks"));
        assertThat(page.locator("#tasks-table")).containsText("Automated Test Task");
    }

    // ──────────────────────────────────────────────
    // TC-21: Delete a task
    // ──────────────────────────────────────────────
    @Test
    @DisplayName("TC-21: Delete a task with confirmation dialog")
    void deleteTask() {
        // Create a throwaway task first
        navigateTo("/tasks/new");
        page.locator("#title").fill("Delete Me Task");
        page.locator("select[id='project.id']")
                .selectOption(new SelectOption().setIndex(1));
        page.locator("#status").selectOption("TODO");
        page.locator("#priority").selectOption("LOW");
        page.locator("#save-btn").click();
        assertThat(page.locator("#tasks-table")).containsText("Delete Me Task");

        // Accept the browser confirm() dialog
        page.onDialog(dialog -> dialog.accept());

        // Find the row and click its delete button
        page.locator("tr", new Page.LocatorOptions().setHasText("Delete Me Task"))
                .locator("button.btn-outline-danger")
                .click();

        // The task should be gone
        assertThat(page.locator("#tasks-table")).not().containsText("Delete Me Task");
    }
}

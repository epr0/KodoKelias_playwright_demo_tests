# PW Demo - Playwright E2E Tests

Standalone Playwright Java project that tests the [PW_Demo](../PW_Demo) Spring Boot application.

## Prerequisites

- Java 17+
- Maven

## Setup (one-time)

```bash
cd PW_Demo_Tests

# Download dependencies
mvn dependency:resolve

# Install Playwright browser binaries (Chromium, Firefox, WebKit)
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
```

## Running Tests

**Step 1** — Start the PW_Demo app in a separate terminal:

```bash
cd ../PW_Demo
mvn clean spring-boot:run
```

**Step 2** — Run the tests:

```bash
cd ../PW_Demo_Tests

# Run all tests
mvn test

# Run a specific test class
mvn test -Dtest="org.example.pw_tests.e2e.LoginTest"

# Run a single test method
mvn test -Dtest="org.example.pw_tests.e2e.LoginTest#adminCanLogIn"

# Run with visible browser (not headless)
mvn test -Dheadless=false

# Run against a different URL
mvn test -Dbase.url=http://localhost:9090
```

## Project Structure

```
PW_Demo_Tests/
├── pom.xml
├── README.md
└── src/test/java/org/example/pw_tests/e2e/
    ├── BaseE2ETest.java       # Browser lifecycle, login helpers
    ├── LoginTest.java         # TC-01 to TC-06: auth flow
    ├── DashboardTest.java     # TC-07 to TC-10: stats, quick actions
    ├── ProjectTest.java       # TC-11 to TC-16: CRUD projects
    ├── TaskTest.java          # TC-17 to TC-21: CRUD tasks, filtering
    └── NavigationTest.java    # TC-22 to TC-25: navbar links
```

## Debugging

### Watch the browser
```bash
mvn test -Dheadless=false
```

### Slow down actions
Uncomment `.setSlowMo(500)` in `BaseE2ETest.java`.

### Take a screenshot mid-test
```java
page.screenshot(new Page.ScreenshotOptions()
    .setPath(java.nio.file.Paths.get("debug.png")));
```

### Record a trace
```java
context.tracing().start(new Tracing.StartOptions()
    .setScreenshots(true).setSnapshots(true));
// ... test actions ...
context.tracing().stop(new Tracing.StopOptions()
    .setPath(java.nio.file.Paths.get("trace.zip")));
// Open at https://trace.playwright.dev
```

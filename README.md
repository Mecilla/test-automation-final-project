# Test Automation Final Project

## Author

- Student: Ali Cem Gulcicek
- Neptun Code: B5ZJ97
- Course: Software Test Automatization in Practice
- Institution: PPKE ITK

## Project Overview

This project implements automated API and web UI testing using Java 21.
The API and UI are separate systems under test, as specified by the course instructor.

- API: Electronics Store backend
- UI: https://www.saucedemo.com/

## Technology Stack

- Java 21
- Gradle 9.9.0
- JUnit Jupiter
- REST Assured
- Selenium WebDriver
- Allure Report
- Jenkins
- Git and GitHub

## Prerequisites

- JDK 21
- Microsoft Edge or another supported browser
- Internet connection for dependencies and UI tests
- Git
- Jenkins for CI execution

The Gradle Wrapper is included. A separate Gradle installation is not required.

## Project Structure

- config: Centralized API and UI configuration
- helpers: Shared request specifications
- pojos: Java response models
- services: Reusable API service methods
- pages: Selenium Page Object Model
- tests: API and UI test classes
- src/test/resources: Environment and reporting configuration
- Jenkinsfile: Continuous integration pipeline
- docs: AI usage documentation and execution evidence

## Running the Tests

Clone the repository and open its root directory.

Start the API backend in a separate terminal:

    java -jar electronics-store-0.0.1-SNAPSHOT.jar

Run all tests on Windows:

    .\gradlew.bat clean test "-Dui.headless=true"

Run only API tests:

    .\gradlew.bat test -Ptag=api --rerun-tasks

Run only UI tests:

    .\gradlew.bat test -Ptag=ui "-Dui.headless=true" --rerun-tasks

Run UI end-to-end tests:

    .\gradlew.bat test -Ptag=e2e "-Dui.headless=true" --rerun-tasks

## Configuration

API settings are stored in src/test/resources/config.properties and
the env directory.

The default API base URL is:

    http://localhost:8080/api/api

UI settings are stored in src/test/resources/ui.properties.

The UI configuration includes the application URL, browser,
headless mode and explicit wait timeout.

Runtime overrides can be provided through Java system properties.

Example:

    .\gradlew.bat test "-Dui.browser=edge" "-Dui.headless=true"

No private credentials are required by the demo applications.
The SauceDemo login uses its publicly provided demonstration credentials.

## API Test Coverage

The API suite contains 9 tests.

### ProductApiTest

- Retrieve all products
- Retrieve a product by ID
- Verify product inventory
- Map product responses to Java POJOs

### NegativeApiTest

- Unknown product returns HTTP 404
- Unknown product inventory returns HTTP 404
- Unknown order returns HTTP 404

### CartApiTest

- Cart item create, read, update and delete operations
- Product selection followed by cart price calculation

Cart tests use independent test data and cleanup operations.

## UI Test Coverage

The UI suite contains 12 tests.

- Successful login
- Incorrect password
- Locked user
- Missing username
- Missing password
- Product catalog information
- Product details consistency
- Adding a product to the cart
- Removing a product
- Checkout field validation
- End-to-end product details and shopping cart journey
- End-to-end complete checkout journey

The Page Object Model separates browser interactions from assertions.
Explicit waits and stable selectors are used instead of fixed delays.

Each UI test has an independent browser lifecycle.

## Reporting

Generate the Allure report after executing the tests:

    .\gradlew.bat allureReport

Report directory:

    build/reports/allure-report/allureReport

Raw Allure results:

    build/allure-results

To view the report using a local web server:

    .\gradlew.bat allureServe

Standard Gradle HTML reports are also available in:

    build/reports/tests/test

UI test failure handling captures browser screenshots before
browser cleanup and attaches them to Allure.

## Jenkins Continuous Integration

The Jenkinsfile defines a declarative pipeline.

### Jenkins Setup

1. Start Jenkins using a supported Java installation.
2. Install the recommended plugins, including Git and Pipeline.
3. Create a Pipeline job named Test-Automation-Final-Project.
4. Select Pipeline script from SCM.
5. Select Git and enter the repository URL.
6. Select the main branch.
7. Set the script path to Jenkinsfile.
8. Configure repository credentials if required.
9. Save the job and select Build Now.

The local Jenkins instance was configured on port 8081.

### Pipeline Workflow

1. Check out the repository.
2. Start the Electronics Store backend on port 18080.
3. Wait until the products API is available.
4. Run all API and headless UI tests.
5. Generate the Allure report.
6. Publish JUnit test results.
7. Archive Allure results, report ZIP and diagnostic artifacts.
8. Stop the backend process.

The generated Allure ZIP can be downloaded from the Jenkins build artifacts.

## Verified Results

The following results were observed on December 3, 2026:

| Suite | Passed | Failed |
| --- | ---: | ---: |
| API | 9 | 0 |
| UI | 12 | 0 |
| Total | 21 | 0 |

Local Gradle execution: BUILD SUCCESSFUL

Local Allure report: 21 passed, 0 failed, 0 broken, 0 skipped.

Jenkins Build #1: SUCCESS

See docs/evidence for execution evidence.

## AI-Assisted Development

AI was used incrementally for test generation, framework development,
debugging, reporting and continuous integration.

Generated solutions were executed and checked during development.
See [AI usage documentation](docs/ai-usage.md) for details.

## Limitations

The UI tests depend on the availability of the external
SauceDemo demonstration website.

The Jenkins pipeline is configured for a Windows agent with Java 21
and Microsoft Edge available.

## Jenkins Execution Screenshot

![Jenkins Build 1](docs/evidence/jenkins-build-1.png)

# REST Assured API Test Automation Framework

A Java 17, Maven, REST Assured, and TestNG project with an independently runnable Grocery Store API suite. The original Google Maps, grocery, Java, TestNG, and file/OAuth demonstrations are retained under `learning-examples/` as reference material; they are not part of the default test run.

## Quick start

Prerequisites: JDK 17+ and Maven 3.8+.

```bash
mvn clean test
```

The default `smoke` group checks the public demo API's health and product endpoints. Set a different base URI with either a Java system property or an environment variable:

```bash
mvn -Dgrocery.api.baseUrl=https://your-api.example test
GROCERY_API_BASE_URL=https://your-api.example mvn test
```

The system property takes precedence over the environment variable. If neither is set, tests use `https://simple-grocery-store-api.click`.

Run the deterministic stub-server tests without network access:

```bash
mvn -Dtest.groups=unit test
```

Run the stateful order workflow separately:

```bash
mvn -Dtest.groups=integration test
```

The integration workflow creates an API client, cart, and order, then deletes the order. It requires the external demo service and may leave a cart behind if a request fails before order creation.

## Project layout

```text
src/test/java/framework/
  client/       Grocery API request operations
  config/       validated base-URI configuration
  specs/        reusable REST Assured request specification
  tests/        smoke and opt-in integration tests
src/test/resources/
  allure.properties
learning-examples/
  src/test/java/   retained original REST Assured and TestNG examples
  *.xml            original TestNG suite examples
.github/
  workflows/ci.yml
  dependabot.yml
```

The framework under `src/test/java/framework/` uses request-scoped REST Assured specifications rather than mutable global `RestAssured.baseURI`; test-generated tokens and IDs remain local to each test. Smoke tests are read-only and can run in parallel. Integration tests are explicitly opt-in.

## Learning examples

`learning-examples/` preserves the original project's Grocery API, Google Maps, POJO, payload, Java, TestNG, Excel, OAuth, download, and upload examples. They are not compiled or run by the framework's Maven build. Some legacy snippets use source-relative paths and mutable properties files; treat them as learning references, not production patterns.

Example configuration files use `.example` suffixes and contain no live values. Copy a template to its expected local filename only when experimenting, and never commit tokens, generated IDs, or API credentials. The Google Maps samples now read `GOOGLE_MAPS_API_KEY` and fail with an explicit error when it is missing.

## Reports and CI

Surefire reports are written under `target/surefire-reports/`; Allure results are written under `target/allure-results/`. The GitHub Actions workflow runs the smoke group on pushes and pull requests and uploads test reports.

## Security and licensing

Do not put credentials or runtime-generated data in tracked files. Configure credentials through environment variables or the GitHub Actions secrets store. The source project had no license file; no license has been added here.

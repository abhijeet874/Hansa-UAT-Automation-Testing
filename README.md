# Hansa Automation

UI automation for the Hansa AI recruitment agent (Brahmaverse suite), built with Selenium WebDriver, TestNG and Maven. The current target is the Prod environment: https://app.brahmaverse.ai/hansa/dashboard

## Stack

- Java 21, Maven 3.9.x
- Selenium 4.27.0 (Selenium Manager fetches the driver; Chrome must be installed)
- TestNG 7.10.2
- ExtentReports 5.1.1

## Layout

```
pom.xml
testng.xml                       suite run by mvn test
src/main/java/hansa/
  base/BaseTest.java             driver setup and teardown
  config/Config.java             reads config/<env>.properties
  pages/                         page objects, one per screen
src/test/java/hansa/tests/       SignInTest, JobCreationTest
src/test/resources/config/       <env>.properties (gitignored) and the committed .example
src/test/resources/testdata/     test data files
reports/                         generated reports (gitignored)
```

## Setup

1. Copy `src/test/resources/config/prod.properties.example` to `prod.properties`.
2. Fill in `login.username` and `login.password`. This file is gitignored; never commit credentials.

## Run

```
mvn test
mvn test "-Dtest=JobCreationTest" "-Dsurefire.suiteXmlFiles="
mvn test -Denv=uat
```

## Conventions

- Page Object Model: locators and screen actions live in `pages/`; tests call page methods only.
- One test class per module, listed in `testng.xml`.
- Code files carry no comments.
- Every run on Prod touches live data; clean up whatever a test creates.

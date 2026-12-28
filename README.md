# Hansa UAT Automation

## Status

| # | Module Title | Test Cases | Progress  |
|---|---|---|---|
| 1 | Sign in | Login lands on Dashboard | 100% |
| 2 | Job creation | Separate jobs with Shortlisting, Screening Call, Interview, Hansa-scheduled Interview, Task, Candidate Verification, Offer Rollout, Default stages shown and Saved draft listed | 100% |
| 3 | Candidate application | Candidate added and counted, Move to On Hold, Move to Rejected, Move to Hired, Delete candidate, Hansa hires matching candidate, Hansa rejects unrelated candidate | 100% |
| 4 | Email outreach | Task email, Verification email, Offer letter email | 100% |
| 5 | Reports | ExtentReport, Full regression run | 100% |

Notes:

- There are 20 test cases in 4 test classes, one per module.
- The last full regression ran on UAT on 28 December 2026: 20 of 20 passed.

## About

UI automation for the Hansa AI recruitment agent (Brahmaverse suite), built with Selenium WebDriver, TestNG and Maven. The primary environment is UAT: https://brahmaa-uat.web.app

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
  mail/TestmailInbox.java        candidate mailbox for the email tests
  pages/                         page objects, one per screen
src/test/java/hansa/reports/     ExtentReports listener, with a screenshot on failure
src/test/java/hansa/tests/       one test class per module, with the shared HansaTest base and JobFlow helper
src/test/resources/config/       local .properties files (gitignored) and the committed .example files
src/test/resources/testdata/     test data files
reports/extent-report.html       written by a suite run (gitignored)
```

## Setup

1. Copy `src/test/resources/config/uat.properties.example` to `uat.properties`.
2. Fill in `login.username` and `login.password`.
3. For the email tests, copy `testmail.properties.example` to `testmail.properties` in the same folder and fill in `testmail.namespace` and `testmail.apikey`. The key can also come from the `TESTMAIL_API_KEY` environment variable.

These local files are gitignored. Never commit credentials or keys.

## Run

The default environment is `prod`, so pass `-Denv=uat` for UAT.

```
mvn test -Denv=uat
mvn test -Denv=uat "-Dtest=JobCreationTest" "-Dsurefire.suiteXmlFiles="
```

UAT needs a Gmail account and a Google Calendar under Others > Connectors, the form `Task Submission`, and the email templates `Automation Task Mail Link` and `Automation Verification Mail`.

## Conventions

- Page Object Model: locators and screen actions live in `pages/`; tests call page methods only.
- One test class per module, listed in `testng.xml`; one `@Test` method per test case.
- Every test method runs alone, in its own browser session.
- Code files carry no comments.
- Tests create real data in the target environment; clean up whatever a test creates.

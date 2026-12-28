# Hansa UI Automation Plan

## 1. Purpose

This plan describes the scope, approach, structure and delivery of the UI automation suite for Hansa, the AI recruitment agent in the Brahmaverse suite. The suite exercises Hansa the way a recruiter and a candidate do, end to end through the browser, so that regressions are found before release.

## 2. Objectives

1. Verify that a recruiter can sign in and reach the Hansa dashboard.
2. Verify that a recruiter can create, configure and publish a job with every supported pipeline stage.
3. Verify that candidates can be applied into published jobs and move through the pipeline.
4. Verify that Hansa reaches out to candidates on every supported channel (Email, Call, WhatsApp) and that the human review steps work.
5. Provide a repeatable, readable report that the team and stakeholders can rely on.

## 3. Environments

| Environment | Role | Notes |
| --- | --- | --- |
| UAT | Primary working environment | All development and verification run here |
| Production | Secondary target | Run by a person with the Production account; the suite is configured per environment |
| Staging | Reference only | Retained for history |

Each environment has its own configuration file selected with `-Denv=<name>`. Credentials live only in local, git-ignored files; committed templates carry blank values.

## 4. Technology and Structure

| Concern | Choice |
| --- | --- |
| Language | Java 21 |
| Build | Maven 3.9.9 |
| Browser driver | Selenium WebDriver 4.27.0 with Selenium Manager |
| Test runner | TestNG 7.10.2 |
| Reporting | ExtentReports 5.1.1 |
| Pattern | Page Object Model |
| Browser mode | Headed Chrome, always |

Layout:

- `src/main/java/hansa/config`: environment configuration loader.
- `src/main/java/hansa/base`: shared test lifecycle (driver start, teardown).
- `src/main/java/hansa/pages`: one page object per screen or step; no assertions inside pages.
- `src/test/java/hansa/tests`: one test class per module and one test method per test case, plus a shared base class and flow helper.
- `src/test/resources/testdata`: test data kept apart from code.
- `src/test/resources/config`: per-environment configuration.
- `testng.xml`: suite definition.

Conventions: unique job titles per run, no comments in code files, locators built on visible labels and stable attributes rather than positions.

## 5. Scope of Coverage

### 5.1 Access

- Sign in with the recruiter account.
- Select the Hansa product and land on the dashboard.

### 5.2 Job creation

- Step 1, Job Details: role, ownership, type, location, schedule and salary.
- Step 2, Job Requirements: generated job description and qualifying criteria with verification.
- Step 3, Job Pipeline: stage configuration (section 5.3).
- Step 4, Job Settings: communication channels and publishing.
- Confirmation that a published job appears as Opened and that a saved draft appears under Draft.

### 5.3 Pipeline stages

Default stages present in every job: New Application, Hired, Rejected, On Hold.

Configurable stages:

| Stage | What is configured |
| --- | --- |
| Shortlisting | Decision maker and ACE score rule |
| Screening Call | Screener, retry count and gap, no-answer action, decision maker |
| Interview | Scheduler (human or Hansa), reach-out and reminder policy, conductor, duration, decision maker |
| Task | Sender, form template, reviewer, decision maker |
| Candidate Verification | Collector, form template, document reviewer, decision maker |
| Offer Rollout | Sender, form template, offer reviewer, hiring decision maker |

Each stage is verified in the pipeline table and then carried through publishing, including the channel prerequisites that stage imposes (for example Voice Call for Screening Call, Email and Calendar for Interview).

### 5.4 Candidate application

- Add candidates into published jobs, using the route the product supports (application form, resume upload or equivalent), chosen after exploration.
- Confirm each candidate lands in New Application and is visible to the recruiter.
- Use dedicated, clearly labeled test candidates so they can be recognized and cleaned up.

### 5.5 Candidate movement through the pipeline

- Verify that Hansa advances or rejects candidates according to the configured stage rules.
- Verify the human review steps performed by the recruiter (qualify, reject, hire, hold).
- Verify the resulting stage and status of each candidate.

### 5.6 Outreach channels

| Channel | Approach | Automation level |
| --- | --- | --- |
| Email | A temporary mailbox inside the repository acts as the candidate; the suite waits for the message and asserts on its content and links | Fully automated |
| Call | A real call reaches a tester's phone | Human in the loop |
| WhatsApp | A real message reaches a tester's phone | Human in the loop |

Human-in-the-loop design: the suite applies a candidate whose phone number belongs to the tester, triggers the outreach, then pauses at a clear prompt. The tester states whether the call or message arrived, and that answer is asserted and recorded in the report. No attempt is made to automate the telephone or WhatsApp clients themselves.

## 6. Test Data Strategy

- Job and stage values come from a properties file so scenarios change without code changes.
- Job titles carry a timestamp so every run is unique and traceable.
- Reusable prerequisites (for example the form template) are documented per environment.
- Candidate identities use dedicated test addresses and the tester's own phone number.
- Data created by runs is identified by its label and cleaned up periodically, since the product offers no bulk delete.

## 7. Execution Approach

- Tests run one class at a time during development and as a full suite for regression.
- Each test is independent: it signs in, builds what it needs and asserts its own outcome.
- Single class: `mvn -q clean test -Denv=uat -Dtest=<Class> -Dsurefire.suiteXmlFiles=`.
- Full suite: `mvn clean test -Denv=uat`.
- Production runs are started by a person with the Production account.

## 8. Reporting

- Maven Surefire reports for every run.
- ExtentReports HTML output with step detail, screenshots on failure and the human-in-the-loop answers.
- Failures name the job title involved so the record can be inspected in the product.

## 9. Risks and Mitigations

| Risk | Mitigation |
| --- | --- |
| Temporary mail services may block automated use or expose messages publicly | Evaluate providers first; prefer one with an API; use only non-sensitive test content |
| Call and WhatsApp cannot be automated | Human-in-the-loop prompts with recorded answers |
| Channel integrations depend on environment setup (Voice Call, WhatsApp, Email, Calendar accounts) | Document prerequisites per environment; fail with a clear message when absent |
| Product features marked Coming Soon change the available options | Keep stage option choices in test data |
| Accumulating test data in shared environments | Unique labels and periodic cleanup |
| Occasional timing flakiness in slow screens | Explicit waits keyed to visible content; investigate repeated failures |

## 10. Delivery Plan

| Phase | Content |
| --- | --- |
| 1 | Foundation: project, configuration, sign-in |
| 2 | Job creation and publishing |
| 3 | Pipeline stages, one test per stage |
| 4 | Default stage assertions |
| 5 | Candidate application into jobs |
| 6 | Email outreach with the temporary mailbox |
| 7 | Call and WhatsApp with human-in-the-loop checks |
| 8 | Reporting, regression run and handover |

Estimated total effort is about 2.5 weeks, targeting completion by 4 January 2027, subject to product stability and access to the required channel accounts.

## 11. Assumptions

- UAT remains available and stable during development.
- The test account keeps its permissions and the channel integrations stay connected.
- A tester is available to answer the human-in-the-loop prompts during those runs.
- Product behavior marked Coming Soon is excluded until released.

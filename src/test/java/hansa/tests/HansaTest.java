package hansa.tests;

import hansa.base.BaseTest;
import hansa.pages.ApplicationsPage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;

public abstract class HansaTest extends BaseTest {

    protected JobFlow flow;

    @BeforeMethod
    public void signInToHansa() throws IOException {
        flow = new JobFlow(driver);
        flow.signInToHansa();
    }

    protected void assertJobOpened() {
        Assert.assertTrue(new JobsPage(driver).isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
    }

    protected void openApplicationsOfPublishedJob() {
        assertJobOpened();
        new JobsPage(driver).openApplications();
    }

    protected void publishWithEmailAccount() {
        JobSettingsPage settings = new JobSettingsPage(driver);
        settings.selectFirstAccount("Email");
        settings.saveAndPublish();
    }

    protected String addCandidate(ApplicationsPage applications, String email) throws IOException {
        File resume = File.createTempFile("resume", ".txt");
        Files.writeString(resume.toPath(), "Test Candidate\nQA Automation Engineer\nSkills: Selenium, Java, TestNG\n");
        String suffix = flow.title().substring(flow.title().length() - 10);
        String candidate = flow.data("candidateName") + " " + suffix;
        applications.addCandidate(candidate, flow.data("candidatePhonePrefix") + suffix.substring(1), email, resume);
        applications.openStage("New Application");
        Assert.assertTrue(applications.isCandidateListed(candidate), "Candidate not listed after adding");
        return candidate;
    }

    protected String generatedEmail() {
        String suffix = flow.title().substring(flow.title().length() - 10);
        return "hansa.cand." + suffix + "@" + flow.data("candidateEmailDomain");
    }
}

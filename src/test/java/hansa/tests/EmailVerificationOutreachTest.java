package hansa.tests;

import hansa.base.BaseTest;
import hansa.mail.MailTmInbox;
import hansa.pages.ApplicationsPage;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

public class EmailVerificationOutreachTest extends BaseTest {

    @Test
    public void hansaEmailsTheVerificationRequestToTheCandidate() throws IOException {
        MailTmInbox inbox = MailTmInbox.create();

        JobFlow flow = new JobFlow(driver);
        flow.signInToHansa();
        flow.reachPipelineStep();

        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addEmailVerificationStage(flow.data("verificationStageName"), flow.data("verificationFormTemplate"),
                flow.data("verificationEmailTemplate"), flow.data("verificationReminderTimes").split(","));
        Assert.assertTrue(pipeline.isStageListed(flow.data("verificationStageName")), "Candidate Verification stage missing from the pipeline");
        pipeline.saveAndContinue();

        JobSettingsPage settings = new JobSettingsPage(driver);
        settings.selectFirstAccount("Email");
        settings.saveAndPublish();

        JobsPage jobs = new JobsPage(driver);
        Assert.assertTrue(jobs.isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
        jobs.openApplications();

        File resume = File.createTempFile("resume", ".txt");
        Files.writeString(resume.toPath(), "Mail Candidate\nQA Automation Engineer\nSkills: Selenium, Java, TestNG\n");
        String suffix = flow.title().substring(flow.title().length() - 10);
        String candidate = flow.data("candidateName") + " " + suffix;

        ApplicationsPage applications = new ApplicationsPage(driver);
        applications.addCandidate(candidate, flow.data("candidatePhonePrefix") + suffix.substring(1), inbox.address(), resume);
        applications.openStage("New Application");
        Assert.assertTrue(applications.isCandidateListed(candidate), "Candidate not listed after adding");
        applications.openCandidate(candidate);
        applications.moveToCustomStage(flow.data("verificationStageName"));
        Assert.assertTrue(applications.isStatusShown(flow.data("verificationStageName")), "Candidate not moved to the Candidate Verification stage");

        Map<String, Object> mail = inbox.waitForMessage(flow.data("verificationEmailSubject"), 180);
        Assert.assertNotNull(mail, "No email received at " + inbox.address());
        Assert.assertTrue(inbox.textOf(mail).contains(flow.data("verificationBodyFragment")), "Email body is missing the expected text");
        String link = inbox.linkIn(mail);
        Assert.assertNotNull(link, "Email has no submission link");
        Assert.assertTrue(link.startsWith("https://"), "Submission link is not https: " + link);

        applications.deleteCandidate();
    }
}

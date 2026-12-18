package hansa.tests;

import hansa.base.BaseTest;
import hansa.mail.MailTmInbox;
import hansa.pages.ApplicationsPage;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;
import hansa.pages.TasksPage;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

public class EmailOfferRolloutOutreachTest extends BaseTest {

    private static final String PDF = "%PDF-1.1\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
            + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 300 200]/Contents 4 0 R/Resources<</Font<</F1 5 0 R>>>>>>endobj\n"
            + "4 0 obj<</Length 44>>stream\nBT /F1 14 Tf 20 100 Td (Offer Letter) Tj ET\nendstream endobj\n"
            + "5 0 obj<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>endobj\ntrailer<</Root 1 0 R/Size 6>>\n%%EOF\n";

    @Test
    public void hansaEmailsTheOfferLetterToTheCandidate() throws IOException {
        MailTmInbox inbox = MailTmInbox.create();

        JobFlow flow = new JobFlow(driver);
        flow.signInToHansa();
        flow.reachPipelineStep();

        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addEmailOfferRolloutStage(flow.data("emailOfferStageName"), flow.data("offerFormTemplate"),
                flow.data("offerEmailTemplate"), flow.data("offerReminderTimes").split(","));
        Assert.assertTrue(pipeline.isStageListed(flow.data("emailOfferStageName")), "Offer Rollout stage missing from the pipeline");
        pipeline.saveAndContinue();

        JobSettingsPage settings = new JobSettingsPage(driver);
        settings.selectFirstAccount("Email");
        settings.saveAndPublish();

        JobsPage jobs = new JobsPage(driver);
        Assert.assertTrue(jobs.isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
        jobs.openApplications();

        File resume = File.createTempFile("resume", ".txt");
        Files.writeString(resume.toPath(), "Offer Candidate\nQA Automation Engineer\nSkills: Selenium, Java, TestNG\n");
        String suffix = flow.title().substring(flow.title().length() - 10);
        String candidate = flow.data("candidateName") + " " + suffix;

        ApplicationsPage applications = new ApplicationsPage(driver);
        applications.addCandidate(candidate, flow.data("candidatePhonePrefix") + suffix.substring(1), inbox.address(), resume);
        applications.openStage("New Application");
        Assert.assertTrue(applications.isCandidateListed(candidate), "Candidate not listed after adding");
        applications.openCandidate(candidate);
        applications.moveToCustomStage(flow.data("emailOfferStageName"));
        Assert.assertTrue(applications.isStatusShown(flow.data("emailOfferStageName")), "Candidate not moved to the Offer Rollout stage");
        String candidateUrl = driver.getCurrentUrl();

        File letter = File.createTempFile("offer", ".pdf");
        Files.write(letter.toPath(), PDF.getBytes(StandardCharsets.ISO_8859_1));

        TasksPage tasks = new TasksPage(driver);
        tasks.open();
        tasks.openPendingTask(flow.title(), flow.data("offerTaskText"));
        tasks.uploadOfferLetter(letter);
        tasks.submitTask();

        Map<String, Object> mail = inbox.waitForMessage(flow.data("offerEmailSubject"), 180);
        Assert.assertNotNull(mail, "No email received at " + inbox.address());
        Assert.assertTrue(inbox.textOf(mail).contains(flow.data("offerBodyFragment")), "Email body is missing the expected text");
        Assert.assertTrue(inbox.hasAttachment(mail), "Offer email has no attachment");
        String link = inbox.linkIn(mail);
        Assert.assertNotNull(link, "Email has no submission link");
        Assert.assertTrue(link.startsWith("https://"), "Submission link is not https: " + link);

        driver.get(candidateUrl);
        applications.deleteCandidate();
    }
}

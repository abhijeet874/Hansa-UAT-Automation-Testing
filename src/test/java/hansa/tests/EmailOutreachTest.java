package hansa.tests;

import hansa.mail.TestmailInbox;
import hansa.pages.ApplicationsPage;
import hansa.pages.JobPipelinePage;
import hansa.pages.TasksPage;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class EmailOutreachTest extends HansaTest {

    private static final String PDF = "%PDF-1.1\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
            + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 300 200]/Contents 4 0 R/Resources<</Font<</F1 5 0 R>>>>>>endobj\n"
            + "4 0 obj<</Length 44>>stream\nBT /F1 14 Tf 20 100 Td (Offer Letter) Tj ET\nendstream endobj\n"
            + "5 0 obj<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>endobj\ntrailer<</Root 1 0 R/Size 6>>\n%%EOF\n";

    private TestmailInbox inbox;
    private JobPipelinePage pipeline;
    private ApplicationsPage applications;

    @BeforeMethod
    public void openPipelineStep() {
        inbox = TestmailInbox.create();
        flow.reachPipelineStep();
        pipeline = new JobPipelinePage(driver);
        applications = new ApplicationsPage(driver);
    }

    @Test
    public void hansaEmailsTheTaskToTheCandidate() throws IOException {
        pipeline.addEmailTaskStage(flow.data("emailTaskStageName"), flow.data("emailTemplateName"), flow.data("taskFormTemplate"),
                flow.data("emailReminderTimes").split(","));
        publishAndMoveCandidateTo("emailTaskStageName");

        assertEmailReceived("emailSubject", "emailBodyFragment");
        applications.deleteCandidate();
    }

    @Test
    public void hansaEmailsTheVerificationRequestToTheCandidate() throws IOException {
        pipeline.addEmailVerificationStage(flow.data("verificationStageName"), flow.data("verificationFormTemplate"),
                flow.data("verificationEmailTemplate"), flow.data("verificationReminderTimes").split(","));
        publishAndMoveCandidateTo("verificationStageName");

        assertEmailReceived("verificationEmailSubject", "verificationBodyFragment");
        applications.deleteCandidate();
    }

    @Test
    public void hansaEmailsTheOfferLetterToTheCandidate() throws IOException {
        pipeline.addEmailOfferRolloutStage(flow.data("emailOfferStageName"), flow.data("offerFormTemplate"),
                flow.data("offerEmailTemplate"), flow.data("offerReminderTimes").split(","));
        publishAndMoveCandidateTo("emailOfferStageName");
        String candidateUrl = driver.getCurrentUrl();

        File letter = File.createTempFile("offer", ".pdf");
        Files.write(letter.toPath(), PDF.getBytes(StandardCharsets.ISO_8859_1));

        TasksPage tasks = new TasksPage(driver);
        tasks.open();
        tasks.openPendingTask(flow.title(), flow.data("offerTaskText"));
        tasks.uploadOfferLetter(letter);
        tasks.submitTask();

        Map<String, Object> mail = assertEmailReceived("offerEmailSubject", "offerBodyFragment");
        Assert.assertTrue(inbox.hasAttachment(mail), "Offer email has no attachment");
        driver.get(candidateUrl);
        applications.deleteCandidate();
    }

    private void publishAndMoveCandidateTo(String stageKey) throws IOException {
        String stage = flow.data(stageKey);
        Assert.assertTrue(pipeline.isStageListed(stage), "Stage missing from the pipeline: " + stage);
        pipeline.saveAndContinue();
        publishWithEmailAccount();
        openApplicationsOfPublishedJob();

        String candidate = addCandidate(applications, inbox.address());
        applications.openCandidate(candidate);
        applications.moveToCustomStage(stage);
        Assert.assertTrue(applications.isStatusShown(stage), "Candidate not moved to the stage: " + stage);
    }

    private Map<String, Object> assertEmailReceived(String subjectKey, String bodyKey) {
        Map<String, Object> mail = inbox.waitForMessage(flow.data(subjectKey), 180);
        Assert.assertNotNull(mail, "No email received at " + inbox.address());
        Assert.assertTrue(inbox.textOf(mail).contains(flow.data(bodyKey)), "Email body is missing the expected text");
        String link = inbox.linkIn(mail);
        Assert.assertNotNull(link, "Email has no submission link");
        Assert.assertTrue(link.startsWith("https://"), "Submission link is not https: " + link);
        return mail;
    }
}

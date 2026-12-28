package hansa.tests;

import hansa.pages.ApplicationsPage;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class JobCreationTest extends HansaTest {

    private JobPipelinePage pipeline;

    @BeforeMethod
    public void openPipelineStep() {
        flow.reachPipelineStep();
        pipeline = new JobPipelinePage(driver);
    }

    @Test
    public void jobWithShortlistingStagePublishes() {
        pipeline.addShortlistingStage(flow.data("stageName"), Integer.parseInt(flow.data("aceScoreAbove")));
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();

        assertJobOpened();
    }

    @Test
    public void jobWithScreeningCallStagePublishes() {
        pipeline.addScreeningCallStage(flow.data("screeningStageName"));
        assertStageListed("screeningStageName");
        pipeline.saveAndContinue();

        JobSettingsPage settings = new JobSettingsPage(driver);
        Assert.assertTrue(settings.isVoiceCallConnected(), "Voice Call is not connected on this environment");
        settings.selectFirstWhatsAppAccount();
        settings.saveAndPublish();

        assertJobOpened();
    }

    @Test
    public void jobWithInterviewStagePublishes() {
        pipeline.addInterviewStage(flow.data("interviewStageName"));
        assertStageListed("interviewStageName");
        pipeline.saveAndContinue();

        JobSettingsPage settings = new JobSettingsPage(driver);
        settings.selectFirstAccount("Email");
        settings.selectFirstAccount("Calendar");
        settings.saveAndPublish();

        assertJobOpened();
    }

    @Test
    public void jobWithHansaScheduledInterviewStagePublishes() {
        pipeline.addHansaScheduledInterviewStage(flow.data("hansaInterviewStageName"),
                flow.data("retryTimes").split(","), flow.data("reminderTimes").split(","));
        assertStageListed("hansaInterviewStageName");
        pipeline.saveAndContinue();

        JobSettingsPage settings = new JobSettingsPage(driver);
        Assert.assertTrue(settings.isVoiceCallConnected(), "Voice Call is not connected on this environment");
        settings.selectFirstAccount("Email");
        settings.selectFirstAccount("Calendar");
        settings.selectFirstWhatsAppAccount();
        settings.saveAndPublish();

        assertJobOpened();
    }

    @Test
    public void jobWithTaskStagePublishes() {
        pipeline.addTaskStage(flow.data("taskStageName"), flow.data("taskFormTemplate"));
        assertStageListed("taskStageName");
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();

        assertJobOpened();
    }

    @Test
    public void jobWithCandidateVerificationStagePublishes() {
        pipeline.addCandidateVerificationStage(flow.data("verificationStageName"), flow.data("verificationFormTemplate"));
        assertStageListed("verificationStageName");
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();

        assertJobOpened();
    }

    @Test
    public void jobWithOfferRolloutStagePublishes() {
        pipeline.addOfferRolloutStage(flow.data("offerStageName"), flow.data("offerFormTemplate"));
        assertStageListed("offerStageName");
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();

        assertJobOpened();
    }

    @Test
    public void publishedJobShowsDefaultStages() {
        pipeline.addTaskStage(flow.data("taskStageName"), flow.data("taskFormTemplate"));
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();
        openApplicationsOfPublishedJob();

        ApplicationsPage applications = new ApplicationsPage(driver);
        for (String stage : new String[] {"New Application", flow.data("taskStageName"), "Hired", "Rejected", "On Hold"}) {
            Assert.assertTrue(applications.hasStage(stage), "Stage tab missing: " + stage);
        }
    }

    @Test
    public void savedDraftJobIsListedUnderDraft() {
        pipeline.addShortlistingStage(flow.data("stageName"), Integer.parseInt(flow.data("aceScoreAbove")));
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAsDraft();

        JobsPage jobs = new JobsPage(driver);
        Assert.assertTrue(jobs.isJobListedAsDraft(flow.title()), "Job is not listed under Draft: " + flow.title());
        Assert.assertFalse(jobs.isJobListedAsOpen(flow.title()), "Draft job is listed under Open: " + flow.title());
    }

    private void assertStageListed(String dataKey) {
        Assert.assertTrue(pipeline.isStageListed(flow.data(dataKey)), "Stage missing from the pipeline: " + flow.data(dataKey));
    }
}

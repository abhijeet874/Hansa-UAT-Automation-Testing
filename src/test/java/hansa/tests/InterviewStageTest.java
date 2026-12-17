package hansa.tests;

import hansa.base.BaseTest;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import java.io.IOException;

import org.testng.Assert;
import org.testng.annotations.Test;

public class InterviewStageTest extends BaseTest {

    @Test
    public void interviewStagesAreAddedAndJobPublishes() throws IOException {
        JobFlow flow = new JobFlow(driver);
        flow.signInToHansa();
        flow.reachPipelineStep();

        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addInterviewStage(flow.data("interviewStageName"));
        Assert.assertTrue(pipeline.isStageListed(flow.data("interviewStageName")), "Interview stage missing from the pipeline");

        pipeline.addHansaScheduledInterviewStage(flow.data("hansaInterviewStageName"),
                flow.data("retryTimes").split(","), flow.data("reminderTimes").split(","));
        Assert.assertTrue(pipeline.isStageListed(flow.data("hansaInterviewStageName")), "Hansa scheduled Interview stage missing from the pipeline");
        pipeline.saveAndContinue();

        JobSettingsPage settings = new JobSettingsPage(driver);
        Assert.assertTrue(settings.isVoiceCallConnected(), "Voice Call is not connected on this environment");
        settings.selectFirstAccount("Email");
        settings.selectFirstAccount("Calendar");
        settings.selectFirstWhatsAppAccount();
        settings.saveAndPublish();

        Assert.assertTrue(new JobsPage(driver).isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
    }
}

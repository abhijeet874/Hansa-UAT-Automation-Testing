package hansa.tests;

import hansa.base.BaseTest;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import java.io.IOException;

import org.testng.Assert;
import org.testng.annotations.Test;

public class ScreeningCallStageTest extends BaseTest {

    @Test
    public void screeningCallStageIsAddedAndJobPublishes() throws IOException {
        JobFlow flow = new JobFlow(driver);
        flow.signInToHansa();
        flow.reachPipelineStep();

        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addScreeningCallStage(flow.data("screeningStageName"));
        Assert.assertTrue(pipeline.isStageListed(flow.data("screeningStageName")), "Screening Call stage missing from the pipeline");
        pipeline.saveAndContinue();

        JobSettingsPage settings = new JobSettingsPage(driver);
        Assert.assertTrue(settings.isVoiceCallConnected(), "Voice Call is not connected on this environment");
        settings.selectFirstWhatsAppAccount();
        settings.saveAndPublish();

        Assert.assertTrue(new JobsPage(driver).isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
    }
}

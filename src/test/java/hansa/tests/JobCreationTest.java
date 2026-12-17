package hansa.tests;

import hansa.base.BaseTest;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import java.io.IOException;

import org.testng.Assert;
import org.testng.annotations.Test;

public class JobCreationTest extends BaseTest {

    @Test
    public void createJobAndPublish() throws IOException {
        JobFlow flow = new JobFlow(driver);
        flow.signInToHansa();
        flow.reachPipelineStep();

        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addShortlistingStage(flow.data("stageName"), Integer.parseInt(flow.data("aceScoreAbove")));
        pipeline.saveAndContinue();

        new JobSettingsPage(driver).saveAndPublish();

        Assert.assertTrue(new JobsPage(driver).isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
    }
}

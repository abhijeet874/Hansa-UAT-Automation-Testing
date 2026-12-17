package hansa.tests;

import hansa.base.BaseTest;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import java.io.IOException;

import org.testng.Assert;
import org.testng.annotations.Test;

public class CandidateVerificationStageTest extends BaseTest {

    @Test
    public void candidateVerificationStageIsAddedAndJobPublishes() throws IOException {
        JobFlow flow = new JobFlow(driver);
        flow.signInToHansa();
        flow.reachPipelineStep();

        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addCandidateVerificationStage(flow.data("verificationStageName"), flow.data("verificationFormTemplate"));
        Assert.assertTrue(pipeline.isStageListed(flow.data("verificationStageName")), "Candidate Verification stage missing from the pipeline");
        pipeline.saveAndContinue();

        new JobSettingsPage(driver).saveAndPublish();

        Assert.assertTrue(new JobsPage(driver).isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
    }
}

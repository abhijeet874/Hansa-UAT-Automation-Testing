package hansa.tests;

import hansa.base.BaseTest;
import hansa.pages.ApplicationsPage;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;
import hansa.pages.JobsPage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.testng.Assert;
import org.testng.annotations.Test;

public class DefaultStagesTest extends BaseTest {

    @Test
    public void candidateMovesThroughDefaultStages() throws IOException {
        JobFlow flow = new JobFlow(driver);
        flow.signInToHansa();
        flow.reachPipelineStep();

        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addTaskStage(flow.data("taskStageName"), flow.data("taskFormTemplate"));
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();

        JobsPage jobs = new JobsPage(driver);
        Assert.assertTrue(jobs.isJobOpened(flow.title()), "Job is not Opened after publish: " + flow.title());
        jobs.openApplications();

        ApplicationsPage applications = new ApplicationsPage(driver);
        for (String stage : new String[] {"New Application", flow.data("taskStageName"), "Hired", "Rejected", "On Hold"}) {
            Assert.assertTrue(applications.hasStage(stage), "Stage tab missing: " + stage);
        }

        File resume = File.createTempFile("resume", ".txt");
        Files.writeString(resume.toPath(), "Test Candidate\nQA Automation Engineer\nSkills: Selenium, Java, TestNG\n");
        String suffix = flow.title().substring(flow.title().length() - 10);
        String candidate = flow.data("candidateName") + " " + suffix;
        String phone = flow.data("candidatePhonePrefix") + suffix.substring(1);
        String email = "hansa.cand." + suffix + "@" + flow.data("candidateEmailDomain");

        applications.addCandidate(candidate, phone, email, resume);
        applications.openStage("New Application");
        Assert.assertTrue(applications.isCandidateListed(candidate), "Candidate not listed after adding");
        Assert.assertEquals(applications.stageCount("New Application"), 1, "New Application count");

        applications.openCandidate(candidate);
        for (String stage : new String[] {"On Hold", "Rejected", "Hired"}) {
            applications.moveTo(stage);
            Assert.assertTrue(applications.isStatusShown(stage), "Status not shown after move to " + stage);
            applications.backToList();
            Assert.assertEquals(applications.stageCount(stage), 1, stage + " count");
            Assert.assertEquals(applications.stageCount("New Application"), 0, "New Application count after move to " + stage);
            applications.openStage(stage);
            applications.openCandidate(candidate);
        }

        applications.deleteCandidate();
        applications.backToList();
        Assert.assertEquals(applications.stageCount("Hired"), 0, "Hired count after delete");
    }
}

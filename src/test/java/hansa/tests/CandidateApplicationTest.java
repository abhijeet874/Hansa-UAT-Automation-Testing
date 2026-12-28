package hansa.tests;

import hansa.pages.ApplicationsPage;
import hansa.pages.JobPipelinePage;
import hansa.pages.JobSettingsPage;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

import org.testng.Assert;
import org.testng.annotations.Test;

public class CandidateApplicationTest extends HansaTest {

    private static String shortlistingJobUrl;

    private ApplicationsPage applications;
    private String candidate;

    @Test
    public void addedCandidateIsCountedInNewApplication() throws IOException {
        addCandidateToTaskPipeline();
        Assert.assertEquals(applications.stageCount("New Application"), 1, "New Application count");

        applications.openCandidate(candidate);
        applications.deleteCandidate();
    }

    @Test
    public void candidateMovesToOnHold() throws IOException {
        assertCandidateMovesTo("On Hold");
    }

    @Test
    public void candidateMovesToRejected() throws IOException {
        assertCandidateMovesTo("Rejected");
    }

    @Test
    public void candidateMovesToHired() throws IOException {
        assertCandidateMovesTo("Hired");
    }

    @Test
    public void deletedCandidateIsRemovedFromTheJob() throws IOException {
        addCandidateToTaskPipeline();
        applications.openCandidate(candidate);
        applications.deleteCandidate();
        applications.backToList();

        Assert.assertEquals(applications.stageCount("New Application"), 0, "New Application count after delete");
    }

    @Test
    public void hansaHiresMatchingCandidate() throws IOException {
        assertHansaMovesUploadedCandidate("matching_resume.txt", "Arjun Testcase", "Hired");
    }

    @Test
    public void hansaRejectsUnrelatedCandidate() throws IOException {
        assertHansaMovesUploadedCandidate("unrelated_resume.txt", "Meera Testcase", "Rejected");
    }

    private void addCandidateToTaskPipeline() throws IOException {
        flow.reachPipelineStep();
        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addTaskStage(flow.data("taskStageName"), flow.data("taskFormTemplate"));
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();
        openApplicationsOfPublishedJob();

        applications = new ApplicationsPage(driver);
        candidate = addCandidate(applications, generatedEmail());
    }

    private void assertCandidateMovesTo(String stage) throws IOException {
        addCandidateToTaskPipeline();
        applications.openCandidate(candidate);
        applications.moveTo(stage);
        Assert.assertTrue(applications.isStatusShown(stage), "Status not shown after move to " + stage);
        applications.backToList();
        Assert.assertEquals(applications.stageCount(stage), 1, stage + " count");
        Assert.assertEquals(applications.stageCount("New Application"), 0, "New Application count after move to " + stage);

        applications.openStage(stage);
        applications.openCandidate(candidate);
        applications.deleteCandidate();
    }

    private void openShortlistingJob() {
        if (shortlistingJobUrl != null) {
            driver.get(shortlistingJobUrl);
            return;
        }
        flow.reachPipelineStep();
        JobPipelinePage pipeline = new JobPipelinePage(driver);
        pipeline.addShortlistingStage(flow.data("stageName"), Integer.parseInt(flow.data("aceScoreAbove")));
        pipeline.saveAndContinue();
        new JobSettingsPage(driver).saveAndPublish();
        openApplicationsOfPublishedJob();
        shortlistingJobUrl = driver.getCurrentUrl();
    }

    private void assertHansaMovesUploadedCandidate(String template, String name, String stage) throws IOException {
        openShortlistingJob();

        String email = generatedEmail();
        String suffix = flow.title().substring(flow.title().length() - 10);
        File resume = ResumeFile.pdf(driver, template, name, email, flow.data("candidatePhonePrefix") + suffix.substring(1));
        ApplicationsPage list = new ApplicationsPage(driver);
        list.uploadResume(resume);

        Assert.assertTrue(list.reachesStage(stage, email, Duration.ofMinutes(10)),
                "Hansa did not move " + email + " to " + stage);
    }
}

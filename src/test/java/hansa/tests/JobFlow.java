package hansa.tests;

import hansa.config.Config;
import hansa.pages.JobDetailsPage;
import hansa.pages.JobRequirementsPage;
import hansa.pages.JobsPage;
import hansa.pages.SignInPage;
import hansa.pages.TourGuard;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

import org.openqa.selenium.WebDriver;

public class JobFlow {

    private final WebDriver driver;
    private final Properties data = new Properties();
    private final String title;

    public JobFlow(WebDriver driver) throws IOException {
        this.driver = driver;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("testdata/job.properties")) {
            data.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        this.title = data.getProperty("role") + " " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMHHmmss"));
    }

    public String title() {
        return title;
    }

    public String data(String key) {
        return data.getProperty(key);
    }

    public void signInToHansa() {
        SignInPage signIn = new SignInPage(driver);
        signIn.login(Config.get("login.username"), Config.get("login.password"));
        signIn.openHansa();
        signIn.waitForUrlContaining("dashboard");
    }

    public void reachPipelineStep() {
        JobsPage jobs = new JobsPage(driver);
        jobs.open();
        jobs.startJobCreation();
        new TourGuard(driver).dismissIfShown();

        JobDetailsPage details = new JobDetailsPage(driver);
        details.fillOwnership(data("role"), title, data("department"), data("priority"), data("owner"), data("manager"));
        details.fillTypeAndJoining(data("jobType"), data("joiningType"), data("locationType"), data("employmentLevel"));
        details.fillLocationAndSchedule(data("location"), data("openings"), data("experienceFrom"), data("experienceTo"),
                data("workingDays"), data("workTimings"));
        details.fillSalary(data("currency"), data("salaryMin"), data("salaryMax"));
        details.saveAndContinue();

        JobRequirementsPage requirements = new JobRequirementsPage(driver);
        requirements.generateJobDescription();
        requirements.saveJobDescription();
        requirements.saveQualifyingCriteria();
    }
}

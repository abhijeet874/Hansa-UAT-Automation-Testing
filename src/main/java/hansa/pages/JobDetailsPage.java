package hansa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class JobDetailsPage extends BasePage {

    public JobDetailsPage(WebDriver driver) {
        super(driver);
    }

    private By field(String label) {
        return By.xpath("//*[normalize-space(text())='" + label + "']/ancestor::div[.//input][1]//input");
    }

    private By dropdown(String label) {
        return By.xpath("//*[normalize-space(text())='" + label + "']/ancestor::div[.//*[@role='combobox']][1]//*[@role='combobox']");
    }

    public void fillOwnership(String role, String title, String department, String priority, String owner, String manager) {
        type(field("Role Name"), role);
        type(field("Job Title"), title);
        selectFromDropdown(dropdown("Department"), department);
        selectFromDropdown(dropdown("Priority"), priority);
        selectFromDropdown(dropdown("Job Owner"), owner);
        selectFromDropdown(dropdown("Hiring Manager"), manager);
    }

    public void fillTypeAndJoining(String jobType, String joiningType, String locationType, String level) {
        selectFromDropdown(dropdown("Job Type"), jobType);
        selectFromDropdown(dropdown("Joining Type"), joiningType);
        selectFromDropdown(dropdown("Location Type"), locationType);
        selectFromDropdown(dropdown("Employment Level"), level);
    }

    public void fillLocationAndSchedule(String location, String openings, String expFrom, String expTo, String days, String timings) {
        type(By.cssSelector("input[placeholder='Enter Location']"), location);
        type(By.cssSelector("input[placeholder='Enter']"), openings);
        type(By.cssSelector("input[placeholder='From']"), expFrom);
        type(By.cssSelector("input[placeholder='To']"), expTo);
        type(By.cssSelector("input[placeholder='Enter Working Days']"), days);
        type(By.cssSelector("input[placeholder='Enter Work Timings']"), timings);
    }

    public void fillSalary(String currency, String min, String max) {
        selectFromDropdown(dropdown("Currency"), currency);
        type(By.cssSelector("input[placeholder='Enter Min Salary']"), min);
        type(By.cssSelector("input[placeholder='Enter Max Salary']"), max);
    }

    public void saveAndContinue() {
        click(By.xpath("//button[normalize-space()='Save & Continue']"));
    }
}

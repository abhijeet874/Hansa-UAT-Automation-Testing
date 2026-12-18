package hansa.pages;

import java.io.File;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ApplicationsPage extends BasePage {

    private final By nameInput = By.xpath("//input[@placeholder='Enter Name']");
    private final By phoneInput = By.xpath("//input[@placeholder='Enter Phone Number']");
    private final By emailInput = By.xpath("//input[@placeholder='Enter Email ID']");
    private final By resumeInput = By.cssSelector("input[type='file']");
    private final By save = By.xpath("//button[normalize-space()='Save']");
    private final By enterDetails = By.xpath("(//*[normalize-space()='Enter Candidate Details'])[last()]");
    private final By demoBanner = By.xpath("//*[normalize-space()='DEMO PROFILE']");
    private final By skipTour = By.xpath("//button[normalize-space()='Skip']");
    private final By candidateMenu = By.xpath("//button[normalize-space()='Next']/following::button[1]");
    private final By moveApplication = By.xpath("(//*[normalize-space()='Move Application'])[last()]");
    private final By delete = By.xpath("//*[@role='menuitem'][normalize-space()='Delete']");
    private final By confirm = By.xpath("//button[normalize-space()='Confirm']");
    private final By confirmDelete = By.xpath("//button[normalize-space()='Yes, Delete']");

    private String listUrl;

    public ApplicationsPage(WebDriver driver) {
        super(driver);
    }

    private By stageTab(String stage) {
        return By.xpath("(//*[starts-with(normalize-space(.),'" + stage + " (') and string-length(normalize-space(.)) < 40])[last()]");
    }

    private By candidateRow(String name) {
        return By.xpath("//*[normalize-space()='" + name + "']");
    }

    public boolean hasStage(String stage) {
        return isPresent(stageTab(stage), 20);
    }

    public int stageCount(String stage) {
        String text = wait.until(d -> d.findElement(stageTab(stage))).getText().trim();
        return Integer.parseInt(text.substring(text.indexOf('(') + 1, text.indexOf(')')));
    }

    public void openStage(String stage) {
        click(stageTab(stage));
    }

    public void addCandidate(String name, String phone, String email, File resume) {
        listUrl = driver.getCurrentUrl();
        click(enterDetails);
        type(nameInput, name);
        type(phoneInput, phone);
        type(emailInput, email);
        driver.findElement(resumeInput).sendKeys(resume.getAbsolutePath());
        pause();
        click(save);
    }

    public boolean isCandidateListed(String name) {
        return isPresent(candidateRow(name), 20);
    }

    public void openCandidate(String name) {
        click(candidateRow(name));
        if (isPresent(demoBanner, 4)) {
            click(skipTour);
            driver.get(listUrl);
            click(candidateRow(name));
        }
    }

    public void moveTo(String stage) {
        click(candidateMenu);
        click(moveApplication);
        click(By.xpath("//*[@role='menuitem'][normalize-space()='" + stage + "']"));
        click(confirm);
    }

    public void moveToCustomStage(String stage) {
        click(candidateMenu);
        click(moveApplication);
        click(By.xpath("//*[@role='menuitem'][normalize-space()='" + stage + "']"));
        click(By.xpath("//button[normalize-space()='Move Applicant']"));
    }

    public boolean isStatusShown(String status) {
        return isPresent(By.xpath("//*[normalize-space()='" + status + "']"), 15);
    }

    public void backToList() {
        driver.get(listUrl);
    }

    public void deleteCandidate() {
        click(candidateMenu);
        click(delete);
        click(confirmDelete);
    }
}

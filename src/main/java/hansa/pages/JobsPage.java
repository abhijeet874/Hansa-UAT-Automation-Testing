package hansa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class JobsPage extends BasePage {

    private final By jobsNav = By.cssSelector("a[href='/hansa/jobs']");
    private final By createJobButton = By.xpath("//button[contains(normalize-space(.),'Create a Job') or contains(normalize-space(.),'Add New')]");

    public JobsPage(WebDriver driver) {
        super(driver);
    }

    private By tab(String name) {
        return By.xpath("//button[normalize-space()='" + name + "']");
    }

    private By card(String title) {
        return By.xpath("(//*[normalize-space()='" + title + "'])[1]");
    }

    public void open() {
        click(jobsNav);
    }

    public void startJobCreation() {
        click(createJobButton);
    }

    public boolean isJobOpened(String title) {
        click(tab("Open"));
        if (!isPresent(card(title), 20)) {
            return false;
        }
        click(card(title));
        return isPresent(By.xpath("//*[normalize-space()='" + title + "']/following::*[normalize-space()='Opened'][1]"), 10);
    }

    public void openApplications() {
        click(By.xpath("//button[starts-with(normalize-space(.),'View Applications')]"));
    }

    public boolean isJobListedAsDraft(String title) {
        click(tab("Draft"));
        return isPresent(card(title), 20);
    }

    public boolean isJobListedAsOpen(String title) {
        click(tab("Open"));
        return isPresent(card(title), 10);
    }
}

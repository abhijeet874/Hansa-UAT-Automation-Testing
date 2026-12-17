package hansa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class JobRequirementsPage extends BasePage {

    private final By generateJd = By.xpath("//button[normalize-space()='Generate JD']");
    private final By jdPreview = By.xpath("//*[contains(normalize-space(.),'Job Description Preview')]");
    private final By qualifyingCriteria = By.xpath("//*[normalize-space()='Qualifying Criteria']");
    private final By confirmVerified = By.xpath("//button[contains(normalize-space(.),'Yes, I') and contains(normalize-space(.),'Verified')]");
    private final By saveAndContinue = By.xpath("//button[normalize-space()='Save & Continue']");

    public JobRequirementsPage(WebDriver driver) {
        super(driver);
    }

    public void generateJobDescription() {
        click(generateJd);
        wait.until(ExpectedConditions.visibilityOfElementLocated(jdPreview));
    }

    public void saveJobDescription() {
        click(saveAndContinue);
        wait.until(ExpectedConditions.visibilityOfElementLocated(qualifyingCriteria));
    }

    public void saveQualifyingCriteria() {
        click(saveAndContinue);
        click(confirmVerified);
    }
}

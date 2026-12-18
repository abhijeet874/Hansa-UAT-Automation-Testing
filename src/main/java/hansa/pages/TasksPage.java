package hansa.pages;

import java.io.File;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class TasksPage extends BasePage {

    private final By uploadFile = By.xpath("(//*[starts-with(normalize-space(.),'Upload File')])[last()]");
    private final By saveAttachment = By.xpath("//button[normalize-space()='Save']");
    private final By submit = By.xpath("//button[normalize-space()='Submit']");
    private final By completed = By.xpath("//*[normalize-space()='Congratulations!']");

    public TasksPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        String url = driver.getCurrentUrl();
        driver.get(url.substring(0, url.indexOf("/hansa")) + "/hansa/tasks");
    }

    public void openPendingTask(String jobTitle, String taskText) {
        By row = By.xpath("(//*[contains(normalize-space(.),'" + jobTitle + "') and contains(normalize-space(.),'" + taskText + "')])[last()]");
        for (int attempt = 0; attempt < 12 && !isPresent(row, 10); attempt++) {
            driver.navigate().refresh();
        }
        click(row);
    }

    public void uploadOfferLetter(File letter) {
        click(uploadFile);
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='file']")));
        input.sendKeys(letter.getAbsolutePath());
        click(saveAttachment);
    }

    public void submitTask() {
        click(submit);
        wait.until(ExpectedConditions.visibilityOfElementLocated(completed));
    }
}

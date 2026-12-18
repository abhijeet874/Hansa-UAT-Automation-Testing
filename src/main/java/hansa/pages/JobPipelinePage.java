package hansa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class JobPipelinePage extends BasePage {

    private final By addStage = By.xpath("//*[normalize-space()='Add your First Stage' or normalize-space()='Add Stage']");
    private final By stageName = By.cssSelector("input[placeholder='Enter Stage Name']");
    private final By stageSave = By.id("job-creation-stage-save-btn");
    private final By aceScoreChip = By.xpath("//button[normalize-space()='ACE Score']");
    private final By operatorDropdown = By.xpath("//*[normalize-space()='ACE Score']/following::*[@role='combobox'][1]");
    private final By thresholdInput = By.cssSelector("input[placeholder='Enter']");
    private final By saveAndContinue = By.xpath("//button[normalize-space()='Save & Continue']");

    public JobPipelinePage(WebDriver driver) {
        super(driver);
    }

    private void chooseStageType(String type) {
        click(addStage);
        click(By.xpath("//button[normalize-space()='" + type + "']"));
    }

    private void choose(String question, String option) {
        click(By.xpath("//label[contains(normalize-space(.),'" + question + "')]/following::*[normalize-space()='" + option + "'][1]"));
    }

    public void addShortlistingStage(String name, int aceScoreAbove) {
        chooseStageType("Shortlisting");
        type(stageName, name);
        choose("Who will be shortlisting", "Hansa");
        click(aceScoreChip);
        selectFromDropdown(operatorDropdown, "Is greater than");
        type(thresholdInput, String.valueOf(aceScoreAbove));
        click(stageSave);
    }

    public void addScreeningCallStage(String name) {
        chooseStageType("Screening Call");
        type(stageName, name);
        choose("Who will screen the candidate on call", "Hansa");
        choose("retry calling a candidate", "3 Times");
        choose("gap between each retry", "1 Hour");
        choose("does not answer the call", "Reject the candidate");
        choose("Who will qualify the candidate for the next round", "Hansa");
        click(stageSave);
    }

    public void addInterviewStage(String name) {
        chooseStageType("Interview");
        type(stageName, name);
        choose("Who will schedule the interview", "Me");
        chooseInterviewTail();
        click(stageSave);
    }

    public void addHansaScheduledInterviewStage(String name, String[] retryTimes, String[] reminderTimes) {
        chooseStageType("Interview");
        type(stageName, name);
        choose("Who will schedule the interview", "Hansa");
        choose("Which communication channel should Hansa use", "Call");
        choose("try reaching out the candidate", "3 Times");
        choose("does not book the interview", "Reject the candidate");
        choose("remind the candidate", "3 Times");
        for (int i = 0; i < retryTimes.length; i++) {
            enterTime(i + 1, retryTimes[i]);
        }
        for (int i = 0; i < reminderTimes.length; i++) {
            enterTime(retryTimes.length + i + 1, reminderTimes[i]);
        }
        chooseInterviewTail();
        click(stageSave);
    }

    private void chooseInterviewTail() {
        choose("Who will conduct the Interview", "Me");
        choose("How long will the interview be", "30 Minutes");
        choose("Who will qualify the candidate for the next round", "Me");
    }

    private void enterTime(int position, String value) {
        By field = By.xpath("(//input[@placeholder='Enter'])[" + position + "]");
        type(field, value);
        click(By.xpath("(//input[@placeholder='Enter'])[" + position + "]/following::li[1]"));
    }

    public void addTaskStage(String name, String formTemplate) {
        chooseStageType("Task");
        type(stageName, name);
        choose("Who will send the task to the candidate", "Me");
        click(By.xpath("//button[normalize-space()='Select Template']"));
        click(By.xpath("(//*[normalize-space()='" + formTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Form']"));
        choose("Who will review the submitted task", "Me");
        choose("Who will qualify the candidate for the next round", "Me");
        click(stageSave);
    }

    public void addCandidateVerificationStage(String name, String formTemplate) {
        chooseStageType("Candidate Verification");
        type(stageName, name);
        choose("Who will collect the details from the candidate", "Me");
        click(By.xpath("//button[normalize-space()='Select Template']"));
        click(By.xpath("(//*[normalize-space()='" + formTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Form']"));
        choose("Who will review the submitted documents", "Me");
        choose("Who will qualify the candidate for the next round", "Me");
        click(stageSave);
    }

    public void addOfferRolloutStage(String name, String formTemplate) {
        chooseStageType("Offer Rollout");
        type(stageName, name);
        choose("Who sends the offer letter", "Me");
        click(By.xpath("//button[normalize-space()='Select Template']"));
        click(By.xpath("(//*[normalize-space()='" + formTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Form']"));
        choose("Who will review the signed offer letter", "Me");
        choose("Who will mark the candidate as hired", "Me");
        click(stageSave);
    }

    public void addEmailTaskStage(String name, String emailTemplate, String formTemplate, String[] reminderTimes) {
        chooseStageType("Task");
        type(stageName, name);
        choose("Who will send the task to the candidate", "Hansa");
        choose("Which communication channel should Hansa use to share the task", "Email");
        click(By.xpath("(//button[normalize-space()='Select Template'])[1]"));
        click(By.xpath("(//*[normalize-space()='" + emailTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Template']"));
        click(By.xpath("//*[contains(text(),'add an attachment')]/following::*[normalize-space()='No'][1]"));
        click(By.xpath("(//button[normalize-space()='Select Template'])[1]"));
        click(By.xpath("(//*[normalize-space()='" + formTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Form']"));
        choose("deadline for task submission", "24 Hours");
        choose("not submitted by the deadline", "Reject the candidate");
        choose("How many reminders should Hansa send", "3 Times");
        for (int i = 0; i < reminderTimes.length; i++) {
            enterTime(i + 1, reminderTimes[i]);
            click(By.xpath("(//*[normalize-space()='Time after sharing task']/following::input[@type='radio'])[" + (2 * (i + 1)) + "]"));
        }
        choose("Who will review the submitted task", "Me");
        choose("Who will qualify the candidate for the next round", "Me");
        click(stageSave);
    }

    public void addEmailVerificationStage(String name, String formTemplate, String emailTemplate, String[] reminderTimes) {
        chooseStageType("Candidate Verification");
        type(stageName, name);
        choose("Who will collect the details from the candidate", "Hansa");
        click(By.xpath("(//button[normalize-space()='Select Template'])[1]"));
        click(By.xpath("(//*[normalize-space()='" + formTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Form']"));
        click(By.xpath("(//button[normalize-space()='Select Template'])[1]"));
        click(By.xpath("(//*[normalize-space()='" + emailTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Template']"));
        click(By.xpath("//*[contains(text(),'add an attachment')]/following::*[normalize-space()='No'][1]"));
        choose("deadline for submission of details", "24 Hours");
        choose("still not submitted by the deadline", "Reject the candidate");
        choose("How many reminders should Hansa send", "3 Times");
        for (int i = 0; i < reminderTimes.length; i++) {
            enterTime(i + 1, reminderTimes[i]);
            click(By.xpath("(//*[normalize-space()='Time after sharing form']/following::input[@type='radio'])[" + (2 * (i + 1)) + "]"));
        }
        choose("Who will review the submitted documents", "Me");
        choose("Who will qualify the candidate for the next round", "Me");
        click(stageSave);
    }

    public void addEmailOfferRolloutStage(String name, String formTemplate, String emailTemplate, String[] reminderTimes) {
        chooseStageType("Offer Rollout");
        type(stageName, name);
        choose("Who sends the offer letter to the candidate", "Hansa");
        click(By.xpath("(//button[normalize-space()='Select Template'])[1]"));
        click(By.xpath("(//*[normalize-space()='" + formTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Form']"));
        click(By.xpath("(//button[normalize-space()='Select Template'])[1]"));
        click(By.xpath("(//*[normalize-space()='" + emailTemplate + "'])[1]"));
        click(By.xpath("//button[normalize-space()='Use Template']"));
        click(By.xpath("//*[contains(text(),'add an attachment')]/following::*[normalize-space()='No'][1]"));
        choose("responsible for uploading", "Me");
        choose("deadline for signed offer letter submission", "24 Hours");
        choose("signed offer letter is still not submitted", "Reject the candidate");
        choose("How many reminders should Hansa send", "3 Times");
        for (int i = 0; i < reminderTimes.length; i++) {
            enterTime(i + 1, reminderTimes[i]);
            click(By.xpath("(//*[normalize-space()='Time after sharing offer letter']/following::input[@type='radio'])[" + (2 * (i + 1)) + "]"));
        }
        choose("Who will review the signed offer letter", "Me");
        choose("Who will mark the candidate as hired", "Me");
        choose("feedback mandatory", "No");
        click(stageSave);
    }

    public boolean isStageListed(String name) {
        return isPresent(By.xpath("//*[normalize-space()='" + name + "']"), 15);
    }

    public void saveAndContinue() {
        click(saveAndContinue);
    }
}

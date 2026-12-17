package hansa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class JobSettingsPage extends BasePage {

    private final By voiceCallConnected = By.xpath("//*[normalize-space()='Voice Call']/ancestor::*[.//*[normalize-space()='Connected']][1]//*[normalize-space()='Connected']");
    private final By firstOption = By.xpath("(//*[@role='option'])[1]");
    private final By publish = By.xpath("//button[normalize-space()='Save and Publish']");
    private final By draft = By.xpath("//button[normalize-space()='Save As Draft']");

    public JobSettingsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isVoiceCallConnected() {
        return isPresent(voiceCallConnected, 10);
    }

    public void selectFirstAccount(String channel) {
        click(By.xpath("//*[normalize-space()='" + channel + "']/ancestor::*[.//button][1]//button"));
        click(firstOption);
    }

    public void selectFirstWhatsAppAccount() {
        selectFirstAccount("WhatsApp");
    }

    public void saveAndPublish() {
        click(publish);
    }

    public void saveAsDraft() {
        click(draft);
    }
}

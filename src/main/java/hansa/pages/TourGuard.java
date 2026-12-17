package hansa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TourGuard extends BasePage {

    private final By tourNext = By.xpath("//button[starts-with(normalize-space(.),'Next (')]");
    private final By skip = By.xpath("//button[normalize-space()='Skip']");
    private final By createFirstJob = By.xpath("//button[contains(normalize-space(.),'Create Your First Job')]");

    public TourGuard(WebDriver driver) {
        super(driver);
    }

    public void dismissIfShown() {
        if (isPresent(tourNext, 3)) {
            click(skip);
            if (isPresent(createFirstJob, 5)) {
                click(createFirstJob);
            }
        }
    }
}

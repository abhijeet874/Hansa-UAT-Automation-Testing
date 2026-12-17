package hansa.tests;

import hansa.base.BaseTest;
import hansa.config.Config;
import hansa.pages.SignInPage;

import org.testng.Assert;
import org.testng.annotations.Test;

public class SignInTest extends BaseTest {

    @Test
    public void loginLandsOnDashboard() {
        SignInPage signInPage = new SignInPage(driver);
        signInPage.login(Config.get("login.username"), Config.get("login.password"));
        signInPage.openHansa();
        signInPage.waitForUrlContaining("dashboard");
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"), "Unexpected URL: " + driver.getCurrentUrl());
    }
}

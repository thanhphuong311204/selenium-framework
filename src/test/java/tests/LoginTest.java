package tests;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import framework.base.BaseTest;
import framework.config.ConfigReader;
import framework.pages.InventoryPage;
import framework.pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test(groups = {"smoke"}, description = "Login with valid credentials")
    @Feature("Authentication")
    @Story("Login with valid user")
    @Description("Verify user can login with valid username/password")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginSuccess() {
        ConfigReader config = ConfigReader.getInstance();
        String username = config.getAppUsername();
        String password = config.getAppPassword();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SkipException("Missing APP_USERNAME or APP_PASSWORD. Set env vars before running tests.");
        }

        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = Allure.step("Login with valid credentials", () ->
                loginPage.login(username, password));

        Allure.step("Verify inventory page is loaded", () ->
                Assert.assertTrue(inventoryPage.isLoaded(), "Inventory page not loaded after login"));
    }
}

package tests;

import java.io.IOException;
import java.util.List;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import framework.base.BaseTest;
import framework.config.ConfigReader;
import framework.model.UserData;
import framework.pages.InventoryPage;
import framework.pages.LoginPage;
import framework.utils.ExcelReader;
import framework.utils.JsonReader;
import framework.utils.TestDataResolver;

public class LoginDDTTest extends BaseTest {

    @DataProvider(name = "excelLoginData", parallel = true)
    public Object[][] getLoginDataFromExcel() {
        String path = "src/test/resources/testdata/login_data.xlsx";
        Object[][] raw = ExcelReader.getData(path, "LoginCases");
        Object[][] resolved = new Object[raw.length][raw[0].length];

        for (int i = 0; i < raw.length; i++) {
            for (int j = 0; j < raw[i].length; j++) {
                String value = raw[i][j] == null ? "" : raw[i][j].toString();
                resolved[i][j] = TestDataResolver.resolve(value);
            }
        }
        return resolved;
    }

    @DataProvider(name = "jsonUsers", parallel = true)
    public Object[][] getUsersFromJson() throws IOException {
        List<UserData> users = JsonReader.readUsers("src/test/resources/testdata/users.json");
        return users.stream()
                .map(u -> new Object[] {
                        TestDataResolver.resolve(u.username),
                        TestDataResolver.resolve(u.password),
                        u.expectSuccess
                })
                .toArray(Object[][]::new);
    }

    @Test(dataProvider = "excelLoginData", groups = {"ddt-excel"})
    @Feature("Authentication")
    @Story("Login with Excel data")
    @Description("Data-driven login using Excel source")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginFromExcel(String username, String password, String expected, String description) {
        if (isMissingCredentials(username, password)) {
            throw new SkipException("Missing APP_USERNAME or APP_PASSWORD for data-driven test: " + description);
        }

        LoginPage loginPage = new LoginPage(getDriver());
        if ("SUCCESS".equalsIgnoreCase(expected)) {
            InventoryPage inventoryPage = Allure.step("Login with Excel data", () ->
                    loginPage.login(username, password));
            Allure.step("Verify inventory page is loaded", () ->
                    Assert.assertTrue(inventoryPage.isLoaded(), "Inventory page not loaded for: " + description));
        } else {
            Allure.step("Login expecting failure", () ->
                    loginPage.loginExpectingFailure(username, password));
            Allure.step("Verify error message", () -> {
                Assert.assertTrue(loginPage.isErrorDisplayed(), "Error should be displayed for: " + description);
                Assert.assertTrue(loginPage.getErrorMessage().contains(expected),
                        "Unexpected error message for: " + description);
            });
        }
    }

    @Test(dataProvider = "jsonUsers", groups = {"ddt-json"})
    @Feature("Authentication")
    @Story("Login with JSON data")
    @Description("Data-driven login using JSON source")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginFromJson(String username, String password, boolean expectSuccess) {
        if (isMissingCredentials(username, password)) {
            throw new SkipException("Missing APP_USERNAME or APP_PASSWORD for JSON data-driven test");
        }

        LoginPage loginPage = new LoginPage(getDriver());
        if (expectSuccess) {
            InventoryPage inventoryPage = Allure.step("Login with JSON data", () ->
                    loginPage.login(username, password));
            Allure.step("Verify inventory page is loaded", () ->
                    Assert.assertTrue(inventoryPage.isLoaded(), "Inventory page not loaded for JSON user"));
        } else {
            Allure.step("Login expecting failure", () ->
                    loginPage.loginExpectingFailure(username, password));
            Allure.step("Verify error is displayed", () ->
                    Assert.assertTrue(loginPage.isErrorDisplayed(), "Error should be displayed for JSON user"));
        }
    }

    private boolean isMissingCredentials(String username, String password) {
        return username == null || password == null;
    }
}

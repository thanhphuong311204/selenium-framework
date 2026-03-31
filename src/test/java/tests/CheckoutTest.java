package tests;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.github.javafaker.Faker;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import framework.base.BaseTest;
import framework.config.ConfigReader;
import framework.pages.CartPage;
import framework.pages.CheckoutStepOnePage;
import framework.pages.CheckoutStepTwoPage;
import framework.pages.InventoryPage;
import framework.pages.LoginPage;

public class CheckoutTest extends BaseTest {

    @Test(groups = {"regression"}, description = "Add item to cart and reach checkout step")
    @Feature("Checkout")
    @Story("Add item to cart and start checkout")
    @Description("Verify user can add item to cart and reach checkout step two")
    @Severity(SeverityLevel.CRITICAL)
    public void testCheckoutFlow() {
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

        Allure.step("Add first item to cart", inventoryPage::addFirstItemToCart);
        Allure.step("Verify cart badge count", () ->
                Assert.assertEquals(inventoryPage.getCartItemCount(), 1, "Cart badge should be 1"));

        CartPage cartPage = Allure.step("Go to cart", inventoryPage::goToCart);
        Allure.step("Verify cart page", () -> {
            Assert.assertTrue(cartPage.isLoaded(), "Cart page not loaded");
            Assert.assertEquals(cartPage.getItemCount(), 1, "Cart should contain 1 item");
        });

        CheckoutStepOnePage stepOne = Allure.step("Go to checkout step one", cartPage::goToCheckout);
        Allure.step("Verify checkout step one page", () ->
                Assert.assertTrue(stepOne.isLoaded(), "Checkout step one not loaded"));

        Faker faker = new Faker();
        Allure.step("Fill checkout information", () ->
                stepOne.fillInformation(faker.name().firstName(), faker.name().lastName(), faker.address().zipCode()));
        CheckoutStepTwoPage stepTwo = Allure.step("Continue to checkout step two", stepOne::continueCheckout);
        Allure.step("Verify checkout step two page", () ->
                Assert.assertTrue(stepTwo.isLoaded(), "Checkout step two not loaded"));
    }
}

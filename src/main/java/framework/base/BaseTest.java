package framework.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import framework.config.ConfigReader;
import framework.utils.ScreenshotUtil;

public abstract class BaseTest {
    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    protected WebDriver getDriver() {
        return tlDriver.get();
    }

    public static WebDriver getDriverFromThread() {
        return tlDriver.get();
    }

    @Parameters({"browser", "env"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String browser,
                      @Optional("") String env) {
        String resolvedEnv = (env == null || env.isBlank())
                ? System.getProperty("env", "dev")
                : env;
        System.setProperty("env", resolvedEnv);

        ConfigReader config = ConfigReader.getInstance();
        String resolvedBrowser = (browser == null || browser.isBlank())
                ? System.getProperty("browser", config.getBrowser())
                : browser;

        WebDriver driver = DriverFactory.createDriver(resolvedBrowser);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(config.getImplicitWait())
        );
        driver.get(config.getBaseUrl());

        tlDriver.set(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (getDriver() != null && result.getStatus() == ITestResult.FAILURE) {
            ScreenshotUtil.capture(getDriver(), result.getName());
        }

        if (getDriver() != null) {
            holdForGridScreenshot();
            getDriver().quit();
            tlDriver.remove();
        }
    }

    private void holdForGridScreenshot() {
        String holdSeconds = System.getProperty("grid.hold.seconds", "0");
        int seconds;
        try {
            seconds = Integer.parseInt(holdSeconds);
        } catch (NumberFormatException e) {
            seconds = 0;
        }

        if (seconds > 0) {
            try {
                Thread.sleep(seconds * 1000L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

package framework.utils;

import java.io.ByteArrayInputStream;

import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import framework.base.BaseTest;
import io.qameta.allure.Allure;

public class ScreenshotOnFailureListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = BaseTest.getDriverFromThread();
        if (driver == null) {
            return;
        }
        byte[] bytes = ScreenshotUtil.captureAsBytes(driver);
        Allure.addAttachment("Screenshot", "image/png", new ByteArrayInputStream(bytes), ".png");
    }
}

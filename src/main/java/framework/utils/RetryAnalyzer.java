package framework.utils;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import framework.config.ConfigReader;

public class RetryAnalyzer implements IRetryAnalyzer {
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetry = ConfigReader.getInstance().getRetryCount();
        if (retryCount < maxRetry) {
            retryCount++;
            System.out.println("[Retry] Retrying (" + retryCount + ") for test: " + result.getName());
            return true;
        }
        return false;
    }
}

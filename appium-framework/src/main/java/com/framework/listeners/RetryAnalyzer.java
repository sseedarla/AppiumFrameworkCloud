package com.framework.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer - Automatically retries failed tests up to MAX_RETRY times.
 *
 * ═══ WHY THIS EXISTS ═══
 * Mobile tests are inherently flaky due to:
 * - Device performance variability
 * - Network latency (especially on cloud platforms)
 * - Animation timing differences
 * - Intermittent WDA/UiAutomator2 connection drops
 *
 * Instead of marking these as failures immediately, we retry up to 2 times.
 * If the test passes on retry, it is marked as passed (with a warning in logs).
 * If it fails all retries, THEN it is marked as a true failure.
 *
 * ═══ HOW TO USE ═══
 * Option 1: Per-test: @Test(retryAnalyzer = RetryAnalyzer.class)
 * Option 2: Global: Use RetryTransformer listener (applies to all tests)
 *
 * ═══ FOR INTERVIEWS ═══
 * "We implement RetryAnalyzer for resilience, but we also track which tests
 * need retries. If a test consistently needs retries, we investigate the
 * root cause rather than masking it. Retries are a safety net, not a fix."
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;
    private static final int MAX_RETRY = 2;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            System.out.println("[RETRY] Retrying test: " + result.getName()
                + " | Attempt: " + retryCount + "/" + MAX_RETRY);
            return true;  // true = retry the test
        }
        return false;  // false = no more retries, mark as failed
    }
}

package com.vknair.android.support;

import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** Retries a failed test once by default (-Pretries=N), so one slow emulator frame doesn't fail a run. */
public class RetryTransformer implements IAnnotationTransformer {

    public static class Retry implements IRetryAnalyzer {
        private final int max = Integer.parseInt(Settings.get("retries", "1"));
        private int attempts;

        @Override
        public boolean retry(ITestResult result) {
            return attempts++ < max;
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(Retry.class);
    }
}

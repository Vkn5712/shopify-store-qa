package com.vknair.android.tests;

import com.vknair.android.screens.CatalogScreen;
import com.vknair.android.support.Driver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    @BeforeClass(alwaysRun = true)
    public void startSession() {
        Driver.start();
    }

    /** Every test starts on the catalog of a freshly reset app: empty cart, signed out. */
    @BeforeMethod(alwaysRun = true)
    public void freshApp() {
        Driver.resetApp();
    }

    @AfterClass(alwaysRun = true)
    public void endSession() {
        Driver.quit();
    }

    protected CatalogScreen catalog() {
        return new CatalogScreen();
    }
}

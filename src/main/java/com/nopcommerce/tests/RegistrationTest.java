package com.nopcommerce.tests;

import com.aventstack.extentreports.Status;
import com.nopcommerce.base.BaseTest;
import com.nopcommerce.pages.HomePage;
import com.nopcommerce.pages.RegistrationPage;
import com.nopcommerce.utils.ExcelUtil;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;


public class RegistrationTest extends BaseTest {

    private HomePage homePage;
    private RegistrationPage regPage;

    private static final String TEST_DATA_FILE = System.getProperty("user.dir") + "/testdata/TestData.xlsx";
    private static final String SHEET_NAME = "UserData";

    // Test data loaded from Excel
    private String validName, validLastName, validEmail, validPassword, validPhone;

    @BeforeClass
    @Override
    public void launchBrowser() {
        super.launchBrowser();
        homePage = new HomePage(driver);
        regPage = new RegistrationPage(driver);

        // Load first row of user data from Excel
        List<Map<String, String>> data = ExcelUtil.readSheet(TEST_DATA_FILE, SHEET_NAME);
        if (!data.isEmpty()) {
            Map<String, String> row = data.get(0);
            validName = row.get("Name");
            validLastName = row.getOrDefault("LastName", "Doe");
            validEmail = row.get("Email");
            validPassword = row.get("Password");
            validPhone = row.get("Phone");
        }
    }

    
    // TC_001: Valid Registration
    
    @Test(priority = 1)
    public void TC_001_ValidRegistration() {
        test = extent.createTest("TC_001 - Valid Registration",
                "Verify user can register with valid details");

        test.log(Status.INFO, "Navigating to registration page");
        navigateTo("register");

        // Use a unique email to avoid duplicates
        String uniqueEmail = "testuser_" + System.currentTimeMillis() + "@test.com";

        test.log(Status.INFO, "Filling registration form with Name: " + validName + ", Email: " + uniqueEmail);
        regPage.fillRegistrationForm(validName, validLastName, uniqueEmail, validPassword, validPassword);

        test.log(Status.INFO, "Clicking Register button");
        regPage.clickRegister();

        test.log(Status.INFO, "Verifying success message");
        Assert.assertTrue(regPage.isSuccessMessageDisplayed(), "Registration success message not displayed");

        test.log(Status.PASS, "Registration completed successfully");

        // Logout after registration for subsequent tests
        homePage.clickLogout();
    }

    
    // TC_002: Registration with Invalid Email
    
    @Test(priority = 2)
    public void TC_002_RegistrationWithInvalidEmail() {
        test = extent.createTest("TC_002 - Registration with Invalid Email",
                "Verify error for invalid email format");

        navigateTo("register");
        test.log(Status.INFO, "Entering invalid email format");
        regPage.fillRegistrationForm(validName, validLastName, "invalid-email", validPassword, validPassword);
        regPage.clickRegister();

        test.log(Status.INFO, "Checking for validation errors");
        List<String> errors = regPage.getMandatoryErrors();
        Assert.assertFalse(errors.isEmpty(), "Expected validation error for invalid email");

        test.log(Status.PASS, "Invalid email validation displayed: " + errors);
    }

    
    // TC_003: Duplicate Email Registration
    
    @Test(priority = 3)
    public void TC_003_DuplicateEmailRegistration() {
        test = extent.createTest("TC_003 - Duplicate Email Registration",
                "Verify error when registering with an already-used email");

        navigateTo("register");

        // First, register with a known email
        String dupEmail = "duplicate_" + System.currentTimeMillis() + "@test.com";
        test.log(Status.INFO, "Registering user with email: " + dupEmail);
        regPage.fillRegistrationForm(validName, validLastName, dupEmail, validPassword, validPassword);
        regPage.clickRegister();
        pause(1000);

        // Logout if registered successfully
        if (homePage.isLogoutDisplayed()) {
            homePage.clickLogout();
        }

        // Try registering again with the same email
        navigateTo("register");
        test.log(Status.INFO, "Re-registering with the same email: " + dupEmail);
        regPage.fillRegistrationForm(validName, validLastName, dupEmail, validPassword, validPassword);
        regPage.clickRegister();

        test.log(Status.INFO, "Verifying duplicate email error message");
        Assert.assertTrue(regPage.isDuplicateEmailMessageDisplayed(),
                "Duplicate email error message not displayed");

        test.log(Status.PASS, "Duplicate email error correctly displayed");
    }

    
    // TC_004: Mandatory Fields Validation
    
    @Test(priority = 4)
    public void TC_004_MandatoryFieldsValidation() {
        test = extent.createTest("TC_004 - Mandatory Fields Validation",
                "Verify errors when submitting blank registration form");

        navigateTo("register");
        test.log(Status.INFO, "Clicking Register with all fields empty");
        regPage.clickRegister();

        List<String> errors = regPage.getMandatoryErrors();
        test.log(Status.INFO, "Validation errors found: " + errors.size());
        Assert.assertTrue(errors.size() >= 3, "Expected multiple mandatory field errors, got: " + errors.size());

        test.log(Status.PASS, "Mandatory field errors displayed: " + errors);
    }

    
    // TC_005: Weak Password Validation
    
    @Test(priority = 5)
    public void TC_005_WeakPasswordValidation() {
        test = extent.createTest("TC_005 - Weak Password Validation",
                "Verify error when password doesn't meet complexity requirements");

        navigateTo("register");
        String weakPwd = "pass";
        test.log(Status.INFO, "Entering weak password: " + weakPwd);
        regPage.fillRegistrationForm(validName, validLastName,
                "weakpwd_" + System.currentTimeMillis() + "@test.com", weakPwd, weakPwd);
        regPage.clickRegister();

        test.log(Status.INFO, "Checking for weak password message");
        Assert.assertTrue(regPage.isWeakPasswordMessageDisplayed(),
                "Weak password validation message not displayed");

        test.log(Status.PASS, "Weak password warning correctly shown");
    }

    
    // TC_006: Registration Without Newsletter
    
    @Test(priority = 6)
    public void TC_006_RegistrationWithoutNewsletter() {
        test = extent.createTest("TC_006 - Registration Without Newsletter",
                "Verify user can register without selecting newsletter");

        navigateTo("register");
        String email = "nonews_" + System.currentTimeMillis() + "@test.com";

        test.log(Status.INFO, "Filling form and unchecking newsletter");
        regPage.fillRegistrationForm(validName, validLastName, email, validPassword, validPassword);
        regPage.uncheckNewsletter();
        regPage.clickRegister();

        Assert.assertTrue(regPage.isSuccessMessageDisplayed(),
                "Registration should succeed without newsletter");

        test.log(Status.PASS, "Registered successfully without newsletter");

        if (homePage.isLogoutDisplayed()) {
            homePage.clickLogout();
        }
    }

    
    // TC_007: Password Mismatch
    
    @Test(priority = 7)
    public void TC_007_PasswordMismatch() {
        test = extent.createTest("TC_007 - Password Mismatch",
                "Verify error when password and confirm password don't match");

        navigateTo("register");
        test.log(Status.INFO, "Entering mismatched passwords");
        regPage.fillRegistrationForm(validName, validLastName,
                "mismatch_" + System.currentTimeMillis() + "@test.com",
                "Password@123", "DifferentPwd@456");
        regPage.clickRegister();

        Assert.assertTrue(regPage.isMismatchPasswordMessageDisplayed(),
                "Password mismatch error message not displayed");

        test.log(Status.PASS, "Password mismatch error correctly displayed");
    }
}

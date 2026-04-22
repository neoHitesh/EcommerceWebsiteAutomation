package com.nopcommerce.tests;

import com.aventstack.extentreports.Status;
import com.nopcommerce.base.BaseTest;
import com.nopcommerce.pages.HomePage;
import com.nopcommerce.pages.LoginPage;
import com.nopcommerce.pages.RegistrationPage;
import com.nopcommerce.utils.ExcelUtil;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;


public class LoginTest extends BaseTest {

    private HomePage homePage;
    private LoginPage loginPage;
    private RegistrationPage regPage;

    private static final String TEST_DATA_FILE = System.getProperty("user.dir") + "/testdata/TestData.xlsx";
    private static final String SHEET_NAME = "UserData";

    // Credentials created during setup
    private String registeredEmail;
    private String registeredPassword;

    @BeforeClass
    @Override
    public void launchBrowser() {
        super.launchBrowser();
        homePage = new HomePage(driver);
        loginPage = new LoginPage(driver);
        regPage = new RegistrationPage(driver);

        // Load data from Excel
        List<Map<String, String>> data = ExcelUtil.readSheet(TEST_DATA_FILE, SHEET_NAME);
        Map<String, String> row = data.get(0);
        registeredPassword = row.get("Password");

        // Register a fresh user so login tests have a valid account
        registeredEmail = "logintest_" + System.currentTimeMillis() + "@test.com";
        navigateTo("register");
        regPage.fillRegistrationForm(
                row.get("Name"),
                row.getOrDefault("LastName", "Doe"),
                registeredEmail,
                registeredPassword,
                registeredPassword);
        regPage.clickRegister();
        pause(1000);

        // Logout after registration
        if (homePage.isLogoutDisplayed()) {
            homePage.clickLogout();
        }
    }

    
    // TC_008: Valid Login
    
    @Test(priority = 1)
    public void TC_008_ValidLogin() {
        test = extent.createTest("TC_008 - Valid Login",
                "Verify user can log in with correct credentials");

        navigateTo("login");
        test.log(Status.INFO, "Logging in with email: " + registeredEmail);
        loginPage.login(registeredEmail, registeredPassword);

        test.log(Status.INFO, "Verifying My Account link is visible");
        Assert.assertTrue(loginPage.isMyAccountDisplayed(), "My Account link not displayed after login");

        test.log(Status.PASS, "Login successful — My Account visible");

        // Logout for next test
        loginPage.clickLogout();
    }

    
    // TC_009: Login with Wrong Password
    
    @Test(priority = 2)
    public void TC_009_LoginWithWrongPassword() {
        test = extent.createTest("TC_009 - Login with Wrong Password",
                "Verify error message for incorrect password");

        navigateTo("login");
        test.log(Status.INFO, "Logging in with correct email and wrong password");
        loginPage.login(registeredEmail, "WrongPassword@999");

        String errorMsg = loginPage.getLoginErrorMessage();
        test.log(Status.INFO, "Error message received: " + errorMsg);
        Assert.assertFalse(errorMsg.isEmpty(), "Expected an error message for wrong password");

        test.log(Status.PASS, "Wrong password error correctly displayed");
    }

    
    // TC_010: Login with Unregistered Email
    
    @Test(priority = 3)
    public void TC_010_LoginWithUnregisteredEmail() {
        test = extent.createTest("TC_010 - Login with Unregistered Email",
                "Verify error when logging in with a non-existent email");

        navigateTo("login");
        String fakeEmail = "nobody_" + System.currentTimeMillis() + "@fake.com";
        test.log(Status.INFO, "Attempting login with unregistered email: " + fakeEmail);
        loginPage.login(fakeEmail, "SomePassword@123");

        String errorMsg = loginPage.getLoginErrorMessage();
        test.log(Status.INFO, "Error message: " + errorMsg);
        Assert.assertTrue(errorMsg.contains("No customer account found") || !errorMsg.isEmpty(),
                "Expected error for unregistered email");

        test.log(Status.PASS, "Unregistered email error correctly displayed");
    }

    
    // TC_011: Login with Invalid Email and Invalid pssword
    
    @Test(priority = 4)
    public void TC_011_LoginWithInvalidCredentials() {
        test = extent.createTest("TC_011 - Login with Invalid Credentials",
                "Verify error for both invalid email and password");

        navigateTo("login");
        test.log(Status.INFO, "Entering invalid email and invalid password");
        loginPage.login("invalidemail@nowhere.com", "BadPwd@000");

        String errorMsg = loginPage.getLoginErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(), "Expected error for invalid credentials");

        test.log(Status.PASS, "Invalid credentials error displayed: " + errorMsg);
    }

    
    // TC_012: Login with Blank Fields
    
    @Test(priority = 5)
    public void TC_012_LoginWithBlankFields() {
        test = extent.createTest("TC_012 - Login with Blank Fields",
                "Verify validation when email and password are left empty");

        navigateTo("login");
        test.log(Status.INFO, "Clicking Login with empty fields");
        loginPage.login("", "");
        loginPage.clickLogin();

        List<String> errors = loginPage.getMandatoryErrors();
        test.log(Status.INFO, "Mandatory errors found: " + errors.size());
        // At minimum the email field should show a required error
        Assert.assertFalse(errors.isEmpty() && loginPage.getLoginErrorMessage().isEmpty(),
                "Expected validation errors for blank fields");

        test.log(Status.PASS, "Blank field validation errors displayed");
    }

    
    // TC_013: Logout Functionality
    
    @Test(priority = 6)
    public void TC_013_LogoutFunctionality() {
        test = extent.createTest("TC_013 - Logout Functionality",
                "Verify user is logged out and redirected correctly");

        // First login
        navigateTo("login");
        test.log(Status.INFO, "Logging in to test logout");
        loginPage.login(registeredEmail, registeredPassword);
        pause(1000);

        Assert.assertTrue(loginPage.isLogoutDisplayed(), "Logout link should be visible after login");

        test.log(Status.INFO, "Clicking Logout");
        loginPage.clickLogout();
        pause(1000);

        test.log(Status.INFO, "Verifying user is logged out — Login link should reappear");
        Assert.assertTrue(homePage.isLoginDisplayed(), "Login link not visible after logout");

        test.log(Status.PASS, "Logout successful — redirected to homepage");
    }
}

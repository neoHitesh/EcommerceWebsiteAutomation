package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;


public class RegistrationPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Form Fields ──
    private final By genderMale = By.xpath("//*[@id='gender']/span[1]/label");
    private final By firstName = By.id("FirstName");
    private final By lastName = By.id("LastName");
    private final By email = By.id("Email");
    private final By newsletter = By.xpath("//*[@id=\'NewsLetterSubscriptions_0__IsActive\']");
    private final By password = By.id("Password");
    private final By confirmPassword = By.id("ConfirmPassword");
    private final By registerButton = By.id("register-button");

    // ── Messages ──
    private final By successMessage = By.xpath("//*[contains(text(),'Your registration completed')]");
    private final By duplicateEmailMsg = By.xpath("//*[contains(text(),'The specified email already exists')]");
    private final By mandatoryErrors = By.xpath("//span[@class='field-validation-error']");
    private final By weakPasswordMsg = By.id("Password-error");
    private final By mismatchPasswordMsg = By.xpath(  "//*[contains(text(),'The password and confirmation password do not match.')]");

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ── Actions ──

    /** Fill the complete registration form */
    public void fillRegistrationForm(String fName, String lName, String emailAddr,
                                     String pwd, String confirmPwd) {
        wait.until(ExpectedConditions.elementToBeClickable(genderMale)).click();
        clearAndType(firstName, fName);
        clearAndType(lastName, lName);
        clearAndType(email, emailAddr);
        clearAndType(password, pwd);
        clearAndType(confirmPassword, confirmPwd);
    }

    /** Uncheck newsletter checkbox if it is currently selected */
    public void uncheckNewsletter() {
        WebElement cb = driver.findElement(newsletter);
        if (cb.isSelected()) {
            cb.click();
        }
    }

    /** Click the Register button */
    public void clickRegister() {
        wait.until(ExpectedConditions.elementToBeClickable(registerButton)).click();
    }

    // ── Verifications ──

    public boolean isSuccessMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isDuplicateEmailMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(duplicateEmailMsg)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getMandatoryErrors() {
        List<WebElement> errors = driver.findElements(mandatoryErrors);
        return errors.stream()
                .map(WebElement::getText)
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    public boolean isWeakPasswordMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(weakPasswordMsg)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isMismatchPasswordMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(mismatchPasswordMsg)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ── Helper ──

    private void clearAndType(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }
}

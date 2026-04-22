package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;


public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Locators ──
    private final By emailField = By.id("Email");
    private final By passwordField = By.id("Password");
    private final By loginButton = By.xpath("//button[contains(@class,'login-button')]");
    private final By logoutLink = By.xpath("//a[@class='ico-logout']");

    // ── Error Messages ──
    private final By wrongPasswordMsg = By.xpath(
            "//*[@id='main']/div/section/div/div[2]/div[1]/div[2]/form/div[1]");
    private final By noUserMsg = By.xpath("//*[contains(text(),'No customer account found')]");
    private final By mandatoryErrors = By.xpath("//span[@class='field-validation-error']");
    private final By myAccountHeader = By.xpath("//a[@class='ico-account']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ── Actions ──

    public void login(String emailAddr, String pwd) {
        clearAndType(emailField, emailAddr);
        clearAndType(passwordField, pwd);
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }

    public void clickLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }

    public void clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink)).click();
    }

    // ── Verifications ──

    public boolean isMyAccountDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(myAccountHeader)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLogoutDisplayed() {
        try {
            return driver.findElement(logoutLink).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getLoginErrorMessage() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(wrongPasswordMsg)).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isNoUserMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(noUserMsg)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getMandatoryErrors() {
        return driver.findElements(mandatoryErrors).stream()
                .map(e -> e.getText().trim())
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    // ── Helper ──

    private void clearAndType(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }
}

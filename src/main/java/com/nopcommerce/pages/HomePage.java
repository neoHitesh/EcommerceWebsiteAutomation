package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class HomePage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Locators ──
    private final By registerLink = By.xpath("//a[@class='ico-register']");
    private final By loginLink = By.xpath("//a[@class='ico-login']");
    private final By logoutLink = By.xpath("//a[@class='ico-logout']");
    private final By myAccountLink = By.xpath("//a[@class='ico-account']");
    private final By searchInput = By.id("small-searchterms");
    private final By searchButton = By.xpath("//button[@type='submit' and contains(@class,'search-box-button')]");
    private final By wishlistLink = By.xpath("//*[@id='topcartlink']/..//a[contains(@href,'wishlist')]");
    private final By cartLink = By.xpath("//*[@id='topcartlink']/a/span[1]");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void clickRegister() {
        wait.until(ExpectedConditions.elementToBeClickable(registerLink)).click();
    }

    public void clickLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginLink)).click();
    }

    public void clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink)).click();
    }

    public void clickMyAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(myAccountLink)).click();
    }

    public void clickWishlist() {
        wait.until(ExpectedConditions.elementToBeClickable(wishlistLink)).click();
    }

    public void clickCart() {
        wait.until(ExpectedConditions.elementToBeClickable(cartLink)).click();
    }

    public void searchProduct(String keyword) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(keyword);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
    }

    public boolean isLogoutDisplayed() {
        try {
            return driver.findElement(logoutLink).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLoginDisplayed() {
        try {
            return driver.findElement(loginLink).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isMyAccountDisplayed() {
        try {
            return driver.findElement(myAccountLink).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}

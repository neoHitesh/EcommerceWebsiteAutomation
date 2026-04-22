package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class ProductPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Locators ──
    private final By addToCartBtn = By.cssSelector("button[id^='add-to-cart-button-']");
    private final By addToWishlistBtn = By.cssSelector("button[id^='add-to-wishlist-button-']");
    private final By quantityInput = By.cssSelector("input[id^='product_enteredQuantity']");
    private final By successNotification = By.xpath("//div[@class='bar-notification success']");
    private final By closeNotification = By.xpath("//div[@class='bar-notification success']//span[@class='close']");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ── Actions ──

    public void addToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn)).click();
    }

    public void addToWishlist() {
        wait.until(ExpectedConditions.elementToBeClickable(addToWishlistBtn)).click();
    }

    public void setQuantity(int qty) {
        WebElement qtyField = wait.until(ExpectedConditions.visibilityOfElementLocated(quantityInput));
        qtyField.clear();
        qtyField.sendKeys(String.valueOf(qty));
    }

    public void closeSuccessNotification() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(closeNotification)).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(successNotification));
        } catch (Exception ignored) {
        }
    }

    // ── Verifications ──

    public boolean isSuccessNotificationDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(successNotification)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}

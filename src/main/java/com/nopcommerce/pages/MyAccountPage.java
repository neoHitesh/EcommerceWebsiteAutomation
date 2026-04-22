package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class MyAccountPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Locators ──
    private final By myAccountBtn = By.xpath("//a[@class='ico-account']");
    private final By ordersLink = By.xpath("//a[contains(@href,'/order/history')]");
    private final By orderRows = By.xpath("//div[@class='order-list']//div[contains(@class,'order-item')]");
    private final By orderDetailButtons = By.xpath("//button[contains(text(),'Details')]");
    private final By noOrdersMsg = By.xpath("//div[@class='no-data']");

    public MyAccountPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ── Actions ──

    public void goToMyAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(myAccountBtn)).click();
    }

    public void goToOrders() {
        wait.until(ExpectedConditions.elementToBeClickable(ordersLink)).click();
    }

    // ── Verifications ──

    public boolean hasOrders() {
        try {
            return !driver.findElements(orderRows).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public int getOrderCount() {
        return driver.findElements(orderRows).size();
    }

    public boolean isNoOrdersMessageDisplayed() {
        try {
            return driver.findElement(noOrdersMsg).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}

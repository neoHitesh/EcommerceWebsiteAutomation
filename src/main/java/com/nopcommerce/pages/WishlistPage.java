package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class WishlistPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Locators ──
    private final By wishlistItems = By.xpath("//table[@class='cart']//td[@class='product']/a");
    private final By addToCartCheckbox = By.xpath("//input[contains(@id,'addtocart')]");
    private final By addToCartButton = By.xpath("//button[@name='addtocartbutton']");
    private final By removeButtons = By.xpath("//button[@class='remove-btn']");
    private final By emptyWishlistMsg = By.xpath("//div[@class='no-data']");
    private final By updateWishlistBtn = By.xpath("//button[@name='updatecart']");

    public WishlistPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ── Actions ──

    
    public void moveFirstItemToCart() {
        List<WebElement> checkboxes = driver.findElements(addToCartCheckbox);
        if (!checkboxes.isEmpty() && !checkboxes.get(0).isSelected()) {
            checkboxes.get(0).click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton)).click();
    }

    
    public void removeFirstItem() {
        List<WebElement> buttons = driver.findElements(removeButtons);
        if (!buttons.isEmpty()) {
            buttons.get(0).click();
        }
    }

    // ── Verifications ──

    /** Get all product names currently in wishlist */
    public List<String> getWishlistProductNames() {
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(wishlistItems));
            return driver.findElements(wishlistItems).stream()
                    .map(WebElement::getText)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return List.of();
        }
    }

   
    public boolean hasItems() {
        return !getWishlistProductNames().isEmpty();
    }

  
    public boolean isWishlistEmpty() {
        try {
            return driver.findElement(emptyWishlistMsg).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    
    public int getItemCount() {
        return getWishlistProductNames().size();
    }
}

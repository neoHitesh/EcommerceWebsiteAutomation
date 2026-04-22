package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class CartPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Locators ──
    private final By cartItems = By.xpath("//table[@class='cart']//td[@class='product']/a");
    private final By removeItemBtn = By.xpath("//button[@class='remove-btn']");
    private final By termsCheckbox = By.id("termsofservice");
    private final By checkoutButton = By.id("checkout");
    private final By emptyCartMsg = By.xpath("//div[@class='no-data']");
    private final By updateCartBtn = By.xpath("//button[@name='updatecart']");
    private final By orderTotalLabel = By.xpath("//span[@class='product-subtotal']");
   
    

 private final By quantityUp = By.cssSelector("button[id^='quantity-up-']");
 private final By quantityDown = By.cssSelector("button[id^='quantity-down-']");
 private final By quantityInput = By.cssSelector("input[id^='product_enteredQuantity_']");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ── Actions ──

  
    
    public void updateQuantity(int qty) {
        
        WebElement qtyField = wait.until(ExpectedConditions.visibilityOfElementLocated(quantityInput));
        int currentQty = Integer.parseInt(qtyField.getAttribute("value").trim());

       
        if (qty > currentQty) {
            for (int i = 0; i < (qty - currentQty); i++) {
                wait.until(ExpectedConditions.elementToBeClickable(quantityUp)).click();
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }
        } else if (qty < currentQty) {
            for (int i = 0; i < (currentQty - qty); i++) {
                wait.until(ExpectedConditions.elementToBeClickable(quantityDown)).click();
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }
        }
    }

    
    public void removeFirstItem() {
        wait.until(ExpectedConditions.elementToBeClickable(removeItemBtn)).click();
    }

    
    public void proceedToCheckout() {
        WebElement terms = wait.until(ExpectedConditions.elementToBeClickable(termsCheckbox));
        if (!terms.isSelected()) {
            terms.click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
    }

    // ── Verifications ──

    public boolean isCartEmpty() {
        try {
            return driver.findElement(emptyCartMsg).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasItems() {
        try {
            return !driver.findElements(cartItems).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public String getOrderTotal() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(orderTotalLabel)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getQuantityValue() {
        return driver.findElement(quantityInput).getAttribute("value");
    }
}

package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


public class CheckoutPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Billing Address (New Address form) ──
    private final By billingFirstName = By.id("BillingNewAddress_FirstName");
    private final By billingLastName = By.id("BillingNewAddress_LastName");
    private final By billingEmail = By.id("BillingNewAddress_Email");
    private final By billingCountry = By.id("BillingNewAddress_CountryId");
    private final By billingState = By.id("BillingNewAddress_StateProvinceId");
    private final By billingCity = By.id("BillingNewAddress_City");
    private final By billingAddress1 = By.id("BillingNewAddress_Address1");
    private final By billingZip = By.id("BillingNewAddress_ZipPostalCode");
    private final By billingPhone = By.id("BillingNewAddress_PhoneNumber");

    // ── Address 
    private final By billingAddressDropdown = By.id("billing-address-select");

    // ── Continue Buttons ──
    private final By billingContinue = By.cssSelector(
            "#billing-buttons-container button.button-1.new-address-next-step-button");
    private final By shippingMethodContinue = By.cssSelector(
            "#shipping-method-buttons-container button");
    private final By paymentMethodContinue = By.cssSelector(
            "#payment-method-buttons-container button");
    private final By paymentInfoContinue = By.cssSelector(
            "#payment-info-buttons-container button");
    private final By confirmOrderButton = By.cssSelector(
            "#confirm-order-buttons-container button");

    // ── Order Confirmation ──
    private final By orderSuccessMessage = By.xpath(
            "//*[contains(text(),'Your order has been successfully processed')]");
    private final By orderNumber = By.xpath("//div[@class='order-number']/strong");

    // ── Guest checkout ──
    private final By checkoutAsGuestBtn = By.xpath(
            "//button[@class='button-1 checkout-as-guest-button']");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    
    // Actions

    public void clickCheckoutAsGuest() {
        wait.until(ExpectedConditions.elementToBeClickable(checkoutAsGuestBtn)).click();
    }

    
    public void selectNewBillingAddress() {
        try {
            WebElement dropdown = driver.findElement(billingAddressDropdown);
            if (dropdown.isDisplayed()) {
                Select sel = new Select(dropdown);
                sel.selectByVisibleText("New Address");
                pause(1000);
            }
        } catch (Exception e) {
            // No address dropdown — new address form is already visible
        }
    }

    
    public void fillBillingAddress(String fName, String lName, String emailAddr,
                                   String country, String state, String city,
                                   String address, String zip, String phone) {

        // If returning user, select "New Address" to show the blank form
        selectNewBillingAddress();

        clearAndType(billingFirstName, fName);
        clearAndType(billingLastName, lName);
        clearAndType(billingEmail, emailAddr);

       
        selectCountry(country);

        pause(3000);
        if (state != null && !state.isEmpty()) {
            selectState(state);
        }

        clearAndType(billingCity, city);
        clearAndType(billingAddress1, address);
        clearAndType(billingZip, zip);
        clearAndType(billingPhone, phone);
    }

   
    private void selectCountry(String country) {
        WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(billingCountry));

        // Wait until the dropdown has more than just the "Select country" placeholder
        waitForDropdownOptions(billingCountry, 2);

        Select sel = new Select(dropdown);
        try {
            sel.selectByVisibleText(country);
        } catch (Exception e) {
            // Fallback: try partial match (e.g., "United States" vs "United States of America")
            System.out.println("Exact country match failed for '" + country + "', trying partial match...");
            boolean found = false;
            for (WebElement option : sel.getOptions()) {
                if (option.getText().toLowerCase().contains(country.toLowerCase())) {
                    sel.selectByVisibleText(option.getText());
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.out.println("Country partial match also failed. Available options:");
                for (WebElement option : sel.getOptions()) {
                    System.out.println("  - '" + option.getText() + "' (value=" + option.getAttribute("value") + ")");
                }
                if (sel.getOptions().size() > 1) {
                    sel.selectByIndex(1);
                }
            }
        }
    }

  
    private void selectState(String state) {
        WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(billingState));

        // Wait until state options are loaded
        waitForDropdownOptions(billingState, 2);

        Select sel = new Select(dropdown);
        try {
            sel.selectByVisibleText(state);
        } catch (Exception e) {
            System.out.println("Exact state match failed for '" + state + "', trying partial match...");
            boolean found = false;
            for (WebElement option : sel.getOptions()) {
                if (option.getText().toLowerCase().contains(state.toLowerCase())) {
                    sel.selectByVisibleText(option.getText());
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.out.println("State not found. Available options:");
                for (WebElement option : sel.getOptions()) {
                    System.out.println("  - '" + option.getText() + "'");
                }
                if (sel.getOptions().size() > 1) {
                    sel.selectByIndex(1);
                }
            }
        }
    }

   
    private void waitForDropdownOptions(By dropdownLocator, int minOptions) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
                WebElement dd = d.findElement(dropdownLocator);
                Select sel = new Select(dd);
                return sel.getOptions().size() >= minOptions;
            });
        } catch (Exception e) {
            System.out.println("Timeout waiting for dropdown options: " + e.getMessage());
        }
    }

    public void clickBillingContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(billingContinue)).click();
        pause(2000);
    }

    public void clickShippingMethodContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(shippingMethodContinue)).click();
        pause(2000);
    }

    public void clickPaymentMethodContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(paymentMethodContinue)).click();
        pause(2000);
    }

    public void clickPaymentInfoContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(paymentInfoContinue)).click();
        pause(2000);
    }

    public void clickConfirmOrder() {
        wait.until(ExpectedConditions.elementToBeClickable(confirmOrderButton)).click();
    }

    /** Complete the entire checkout flow after billing is filled */
    public void completeCheckoutSteps() {
        clickBillingContinue();
        clickShippingMethodContinue();
        clickPaymentMethodContinue();
        clickPaymentInfoContinue();
        clickConfirmOrder();
    }

    
    // Verifications
    

    public boolean isOrderSuccessDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(orderSuccessMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getOrderNumber() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(orderNumber)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    
    // Helpers
    

    private void clearAndType(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    private void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
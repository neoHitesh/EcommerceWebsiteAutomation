package com.nopcommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class SearchResultsPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ── Locators ──
    private final By productTitles = By.xpath("//h2[@class='product-title']/a");
    private final By noResultMessage = By.xpath("//*[contains(text(),'No products were found')]");
    private final By searchWarning = By.xpath("//div[@class='warning']");
    private final By searchInput = By.id("small-searchterms");
    private final By searchButton = By.xpath("//button[contains(@class,'search-box-button')]");
    private final By autocompleteSuggestions = By.xpath("//ul[@id='ui-id-1']/li");

    // Advanced search page locators
    private final By advancedSearchCheckbox = By.id("advs");
    private final By categoryDropdown = By.id("cid");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ── Actions ──

    public void searchFor(String keyword) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(keyword);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
    }

    // ── Verifications ──

    /** Get the list of product names shown in search results */
    public List<String> getProductNames() {
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(productTitles));
            return driver.findElements(productTitles).stream()
                    .map(WebElement::getText)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return List.of();
        }
    }

    
    public boolean isNoResultMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(noResultMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

   
    public boolean isSearchWarningDisplayed() {
        try {
            return driver.findElement(searchWarning).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

   
    public boolean hasResults() {
        return !getProductNames().isEmpty();
    }

   
    public int getResultCount() {
        return getProductNames().size();
    }
}

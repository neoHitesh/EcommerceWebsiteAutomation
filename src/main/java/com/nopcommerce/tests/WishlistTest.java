package com.nopcommerce.tests;

import com.aventstack.extentreports.Status;
import com.nopcommerce.base.BaseTest;
import com.nopcommerce.pages.*;
import com.nopcommerce.utils.ExcelUtil;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;


public class WishlistTest extends BaseTest {

    private HomePage homePage;
    private LoginPage loginPage;
    private RegistrationPage regPage;
    private SearchResultsPage searchPage;
    private ProductPage productPage;
    private WishlistPage wishlistPage;

    private static final String TEST_DATA_FILE = System.getProperty("user.dir") + "/testdata/TestData.xlsx";
    private static final String PRODUCT_DATA_FILE = System.getProperty("user.dir") + "/testdata/ProductData.xlsx";

    private List<String> productNames;
    private String testEmail;
    private String testPassword;

    @BeforeClass
    @Override
    public void launchBrowser() {
        super.launchBrowser();
        homePage = new HomePage(driver);
        loginPage = new LoginPage(driver);
        regPage = new RegistrationPage(driver);
        searchPage = new SearchResultsPage(driver);
        productPage = new ProductPage(driver);
        wishlistPage = new WishlistPage(driver);

        // Load product names from ProductData.xlsx
        productNames = ExcelUtil.readColumn(PRODUCT_DATA_FILE, "Products", "ProductName");

        // Load user data and register a fresh account for wishlist tests
        List<Map<String, String>> userData = ExcelUtil.readSheet(TEST_DATA_FILE, "UserData");
        Map<String, String> row = userData.get(0);
        testPassword = row.get("Password");
        testEmail = "wishlist_" + System.currentTimeMillis() + "@test.com";

        // Register
        navigateTo("register");
        regPage.fillRegistrationForm(row.get("Name"), row.getOrDefault("LastName", "Doe"),
                testEmail, testPassword, testPassword);
        regPage.clickRegister();
        pause(1000);

        // After registration, user is auto-logged-in on nopCommerce
        if (!homePage.isLogoutDisplayed()) {
            navigateTo("login");
            loginPage.login(testEmail, testPassword);
            pause(1000);
        }
    }

    
    // TC_019: Add Products to Wishlist
    
    @Test(priority = 1)
    public void TC_019_AddProductsToWishlist() {
        test = extent.createTest("TC_019 - Add Products to Wishlist",
                "Add multiple products from ProductData.xlsx to wishlist");

        test.log(Status.INFO, "Total products to add: " + productNames.size());
        int addedCount = 0;

        for (String productName : productNames) {
            test.log(Status.INFO, "Searching for product: " + productName);
            navigateTo("");
            homePage.searchProduct(productName);
            pause(1500);

            List<String> results = searchPage.getProductNames();

            if (results.isEmpty()) {
                test.log(Status.WARNING, "Product not found in search: " + productName + " — skipping");
                continue;
            }

            test.log(Status.INFO, "Opening product: " + results.get(0));
            clickElement(org.openqa.selenium.By.xpath(
                    "//h2[@class='product-title']/a[contains(text(),'" +
                            escapeXPath(results.get(0)) + "')]"));
            pause(1000);

            test.log(Status.INFO, "Adding to wishlist");
            productPage.addToWishlist();
            pause(1500);

            if (productPage.isSuccessNotificationDisplayed()) {
                test.log(Status.PASS, "Successfully added to wishlist: " + productName);
                productPage.closeSuccessNotification();
                addedCount++;
            } else {
                test.log(Status.WARNING, "Notification not shown for: " + productName);
            }
        }

        test.log(Status.INFO, "Total products added to wishlist: " + addedCount + " / " + productNames.size());
        Assert.assertTrue(addedCount > 0, "At least one product should have been added to wishlist");
    }

    
    // TC_020: Remove Product from Wishlist
    
    @Test(priority = 2, dependsOnMethods = "TC_019_AddProductsToWishlist")
    public void TC_020_RemoveProductFromWishlist() {
        test = extent.createTest("TC_020 - Remove Product from Wishlist",
                "Verify user can remove an item from wishlist");

        navigateTo("wishlist");
        pause(1500);

        int beforeCount = wishlistPage.getItemCount();
        test.log(Status.INFO, "Wishlist items before removal: " + beforeCount);

        if (beforeCount == 0) {
            test.log(Status.SKIP, "No items in wishlist to remove");
            return;
        }

        test.log(Status.INFO, "Removing first item from wishlist");
        wishlistPage.removeFirstItem();
        pause(2000);

        navigateTo("wishlist");
        pause(1500);
        int afterCount = wishlistPage.getItemCount();
        test.log(Status.INFO, "Wishlist items after removal: " + afterCount);

        Assert.assertTrue(afterCount < beforeCount,
                "Wishlist count should decrease after removal");

        test.log(Status.PASS, "Item removed successfully — count went from " + beforeCount + " to " + afterCount);
    }

    
    // TC_021: Move Wishlist Item to Cart
    
    @Test(priority = 3, dependsOnMethods = "TC_019_AddProductsToWishlist")
    public void TC_021_MoveWishlistItemToCart() {
        test = extent.createTest("TC_021 - Move Wishlist Item to Cart",
                "Verify wishlist item can be transferred to shopping cart");

        navigateTo("wishlist");
        pause(1500);

        if (!wishlistPage.hasItems()) {
            test.log(Status.SKIP, "No items in wishlist to move");
            return;
        }

        List<String> wishlistBefore = wishlistPage.getWishlistProductNames();
        test.log(Status.INFO, "Wishlist items: " + wishlistBefore);

        test.log(Status.INFO, "Moving first item to cart");
        wishlistPage.moveFirstItemToCart();
        pause(2000);

        String currentUrl = driver.getCurrentUrl();
        test.log(Status.INFO, "Current URL after move: " + currentUrl);

        boolean movedToCart = currentUrl.contains("cart");
        Assert.assertTrue(movedToCart, "Should redirect to cart after moving item");

        test.log(Status.PASS, "Wishlist item successfully moved to cart");
    }

    
    private String escapeXPath(String text) {
        if (text.contains("'")) {
            return text.replace("'", "\\'");
        }
        return text;
    }
}
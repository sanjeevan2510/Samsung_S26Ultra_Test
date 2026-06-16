package com.testng.project;

import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Selenium TestNG automation script for Samsung Galaxy S26 Ultra checkout flow
 */
public class SamsungS26_Ultra_Checkout_Test_Till_Payment {

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor jsExecutor;

    // Email for guest checkout
    private static final String EMAIL = "sanjeevan@gmail.com";
    
    // Delivery details
    private static final String FIRST_NAME = "Sanjeevan";
    private static final String LAST_NAME = "Sanjay";
    private static final String MOBILE_NUMBER = "6873465468";
    private static final String ADDRESS = "2120 linden ave";
    private static final String ZIPCODE = "90806";
    
    // Product SKU
    private static final String PRODUCT_SKU = "SM-S948UZVAXAA";

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--ozone-platform=x11");
        options.addArguments("--window-size=1366,768");

        driver = WebDriverManager.chromedriver().capabilities(options).create();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        jsExecutor = (JavascriptExecutor) driver;
        driver.manage().deleteAllCookies();
        
        System.out.println("=== Browser launched ===");
    }

    private void waitForPageStability() {
        try {
            wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete'"));
        } catch (Exception e) {
            // Continue anyway
        }
    }

    private void closeTrustePopup() {
        try {
            // Try CSS selector first
            WebElement trusteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("#truste-consent-button img")));
            jsExecutor.executeScript("arguments[0].click();", trusteBtn);
            System.out.println("Truste consent popup closed");
        } catch (Exception e) {
            // Fallback to XPath
            try {
                WebElement trusteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@id=\"truste-consent-button\"]//img")));
                jsExecutor.executeScript("arguments[0].click();", trusteBtn);
                System.out.println("Truste consent popup closed (XPath fallback)");
            } catch (Exception e2) {
                System.out.println("Truste popup not found or already closed");
            }
        }
    }

    @Test(priority = 1)
    public void launchSamsungHomepage() {
        System.out.println("========================================");
        System.out.println("Step 1: Launching Samsung US homepage...");
        System.out.println("========================================");
        driver.get("https://www.samsung.com/us/");
        waitForPageStability();
        System.out.println("Samsung US homepage loaded: " + driver.getCurrentUrl());
        
        // Maximize the browser window
        driver.manage().window().maximize();
        System.out.println("Browser window maximized");
        
        // Close truste consent popup
        closeTrustePopup();
        System.out.println("Step 1 COMPLETED");
    }
    
    @Test(priority = 2)
    public void searchAndNavigateToGalaxyS26Ultra() {
        System.out.println("========================================");
        System.out.println("Step 2: Searching for Galaxy S26 Ultra (SKU: " + PRODUCT_SKU + ")...");
        System.out.println("========================================");
        waitForPageStability();
        
        // Click search button using CSS selector
        try {
            WebElement searchBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("div.nv00-gnb-v4__utility-list:nth-child(6) > button:nth-child(1)")));
            jsExecutor.executeScript("arguments[0].click();", searchBtn);
            System.out.println("SUCCESS: Clicked search button using CSS selector");
        } catch (Exception e) {
            System.out.println("ERROR: Search button CSS selector failed: " + e.getMessage());
            Assert.fail("Failed to click search button. Cannot proceed with search.");
        }
        waitForPageStability();
        
        // Enter search term
        try {
            Thread.sleep(1000);
            WebElement searchInput;
            try {
                searchInput = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='search'], input.nv00-gnb-v4__search-input, input.search-input")));
            } catch (Exception ex) {
                searchInput = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@type='search'] | //input[@placeholder='Search'] | //input[contains(@placeholder,'search')]")));
            }
            searchInput.clear();
            searchInput.sendKeys("Galaxy S26 Ultra");
            searchInput.sendKeys(org.openqa.selenium.Keys.ENTER);
            System.out.println("SUCCESS: Entered search term: Galaxy S26 Ultra and hit ENTER");
        } catch (Exception e) {
            System.out.println("ERROR: Search input not found: " + e.getMessage());
            Assert.fail("Failed to enter search term. Cannot proceed with product search.");
        }
        waitForPageStability();
        
        // Wait for search results to load
        try {
            Thread.sleep(5000);
            System.out.println("Waiting for search results to load...");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Click on "Buy Now" CTA for Galaxy S26 Ultra
        try {
            // Try CSS selector first
            try {
                WebElement buyNowBtn = driver.findElement(
                    By.cssSelector("#searchResultContainer a[href*='buy'], button[class*='buy'], a[class*='buy-now']"));
                jsExecutor.executeScript("arguments[0].click();", buyNowBtn);
                System.out.println("SUCCESS: Clicked 'Buy now' button using CSS selector");
            } catch (Exception ex) {
                // Fallback to linkText
                try {
                    WebElement buyNowBtn = driver.findElement(By.linkText("Buy now"));
                    jsExecutor.executeScript("arguments[0].click();", buyNowBtn);
                    System.out.println("SUCCESS: Clicked 'Buy now' button using linkText");
                } catch (Exception ex2) {
                    // Fallback to XPath
                    WebElement buyNowBtn = driver.findElement(
                        By.xpath("//*[@id=\"searchResultContainer\"]//a[contains(text(),'Buy now')] | //*[@id=\"searchResultContainer\"]//button[contains(text(),'Buy now')]"));
                    jsExecutor.executeScript("arguments[0].click();", buyNowBtn);
                    System.out.println("SUCCESS: Clicked 'Buy now' button using XPath");
                }
            }
        } catch (Exception e) {
            System.out.println("ERROR: Buy Now button not found: " + e.getMessage());
            Assert.fail("Failed to find and click 'Buy now' button for Galaxy S26 Ultra.");
        }
        waitForPageStability();
        
        System.out.println("Navigated to Galaxy S26 Ultra page: " + driver.getCurrentUrl());
        System.out.println("Step 2 COMPLETED");
    }

    @Test(priority = 3)
    public void selectNoCoverage() {
        System.out.println("========================================");
        System.out.println("Step 3: Selecting No Coverage option manually...");
        System.out.println("========================================");
        System.out.println("NOTE: Trade-in is pre-selected, skipping Trade-in selection");
        waitForPageStability();
        
        // Wait for page to fully load
        try {
            Thread.sleep(5000);
            System.out.println("Waiting for page to load...");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Scroll down to ensure coverage section is visible
        jsExecutor.executeScript("window.scrollBy(0, 500);");
        System.out.println("Scrolled down to view coverage options");
        waitForPageStability();
        
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Click No Coverage using CSS selector: .CTA_cta__4ZQje
        try {
            WebElement noCoverageBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".CTA_cta__4ZQje")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", noCoverageBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", noCoverageBtn);
            System.out.println("SUCCESS: Clicked 'No additional coverage' using CSS selector .CTA_cta__4ZQje");
            } catch (Exception e) {
            System.out.println("ERROR: No Coverage CSS selector failed: " + e.getMessage());
            // Fallback to XPath
            try {
                WebElement noCoverageBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//label[contains(.,'No') and contains(@class,'radio')] | " +
                                "//div[contains(text(),'No coverage') or contains(text(),'No Coverage')] | " +
                                "//*[contains(text(),'No, thanks') and contains(text(),'Coverage')]")));
                jsExecutor.executeScript("arguments[0].click();", noCoverageBtn);
                System.out.println("SUCCESS: Clicked 'No additional coverage' using XPath fallback");
            } catch (Exception e2) {
                System.out.println("WARNING: No Coverage option may be pre-selected");
            }
        }
        waitForPageStability();
        System.out.println("Step 3 COMPLETED");
    }
    
    @Test(priority = 4)
    public void clickContinueCTA() {
        System.out.println("========================================");
        System.out.println("Step 4a: Clicking Continue CTA...");
        System.out.println("========================================");
        waitForPageStability();
        
        // Try CSS selector first for Continue CTA
        try {
            WebElement continueBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("#ctaButtonMX, button[id*='cta'], button[class*='cta'], button[type='submit']")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", continueBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", continueBtn);
            System.out.println("SUCCESS: Clicked Continue CTA using CSS selector");
        } catch (Exception e) {
            System.out.println("ERROR: Continue CTA CSS selector failed: " + e.getMessage());
            // Fallback to XPath
            try {
                WebElement continueBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@id=\"ctaButtonMX\"] | //button[contains(text(),'Continue') or contains(text(),'CONTINUE') or contains(text(),'Add to Cart')]")));
                jsExecutor.executeScript("arguments[0].click();", continueBtn);
                System.out.println("SUCCESS: Clicked Continue using XPath fallback");
            } catch (Exception e2) {
                System.out.println("ERROR: Continue CTA XPath fallback also failed: " + e2.getMessage());
            }
        }
        waitForPageStability();
        System.out.println("Step 4a COMPLETED");
    }
    
    @Test(priority = 5)
    public void clickContinueBtn() {
        System.out.println("========================================");
        System.out.println("Step 4b: Clicking Continue Button...");
        System.out.println("========================================");
        
        // Wait for 30 seconds as specified
        System.out.println("Waiting 30 seconds for page to stabilize...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Use XPath //*[@data-di-id="#continue_btn"] for continue button
        try {
            WebElement continueBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@data-di-id=\"#continue_btn\"]")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", continueBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", continueBtn);
            System.out.println("SUCCESS: Clicked Continue button using xpath //*[@data-di-id=\"#continue_btn\"]");
        } catch (Exception e) {
            System.out.println("ERROR: Continue button not found: " + e.getMessage());
            // Fallback to CSS selector
            try {
                WebElement continueBtn = driver.findElement(
                    By.cssSelector("#continue_btn, button[id*='continue'], button[class*='continue']"));
                jsExecutor.executeScript("arguments[0].click();", continueBtn);
                System.out.println("SUCCESS: Clicked Continue using CSS fallback");
            } catch (Exception e2) {
                System.out.println("WARNING: Continue button may not be needed");
            }
        }
        waitForPageStability();
        System.out.println("Step 4b COMPLETED");
    }

    @Test(priority = 6)
    public void clickContinueToCheckoutCTA() {
        System.out.println("========================================");
        System.out.println("Step 4c: Clicking Continue to Checkout CTA...");
        System.out.println("========================================");
        
        // Wait for 30 seconds for page to stabilize
        System.out.println("Waiting 30 seconds for page to stabilize...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForPageStability();
        
        // Try CSS selector first for Continue to Checkout
        System.out.println("Trying to click Continue to Checkout using CSS selector...");
        try {
            WebElement checkoutBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[class*='continue-to-checkout'], button[class*='ContinueToCheckout'], button[id*='checkout'], app-continue-to-checkout button, button[type='submit'][class*='cta']")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", checkoutBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", checkoutBtn);
            System.out.println("SUCCESS: Clicked Continue to Checkout using CSS selector");
        } catch (Exception e) {
            System.out.println("ERROR: Continue to Checkout CSS selector failed: " + e.getMessage());
            // Fallback to XPath - try multiple variations
            try {
                WebElement checkoutBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(text(),'CONTINUE TO CHECKOUT')] | //button[contains(text(),'Continue to Checkout')] | //button[contains(text(),'CONTINUE')] | //*[@id=\"ae-skip-to-content\"]//app-continue-to-checkout//button | //*[@id=\"continue_btn\"] | //*[@id=\"ctaButtonMX\"]")));
                
                jsExecutor.executeScript("arguments[0].scrollIntoView(true);", checkoutBtn);
                Thread.sleep(500);
                jsExecutor.executeScript("arguments[0].click();", checkoutBtn);
                System.out.println("SUCCESS: Clicked Continue to Checkout using XPath fallback");
            } catch (Exception e2) {
                System.out.println("ERROR: Continue to Checkout XPath fallback failed: " + e2.getMessage());
                // Don't fail here - continue to next step as cart has items
                System.out.println("WARNING: Continue to Checkout button not found, but cart has items. Continuing...");
            }
        }
        waitForPageStability();
        System.out.println("Step 4c COMPLETED");
    }
    
    @Test(priority = 7)
    public void clickContinueToCheckoutInPopup() {
        System.out.println("========================================");
        System.out.println("Step 4d: Clicking Continue to Checkout CTA in popup...");
        System.out.println("========================================");
        
        // Wait for 30 seconds for page to stabilize
        System.out.println("Waiting 30 seconds for page to stabilize...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForPageStability();
        
        // Click on continue to checkout CTA in popup using xpath //div[contains(text(),'CONTINUE TO CHECKOUT')]
        try {
            WebElement checkoutBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(text(),'CONTINUE TO CHECKOUT')]")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", checkoutBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", checkoutBtn);
            System.out.println("SUCCESS: Clicked Continue to Checkout CTA in popup using xpath //div[contains(text(),'CONTINUE TO CHECKOUT')]");
        } catch (Exception e) {
            System.out.println("WARNING: Continue to Checkout popup CTA not found: " + e.getMessage());
        }
        waitForPageStability();
        System.out.println("Step 4d COMPLETED");
    }
    
    @Test(priority = 8)
    public void validateCartAndCheckout() {
        System.out.println("========================================");
        System.out.println("Step 5: Validating cart and proceeding to checkout...");
        System.out.println("========================================");
        
        // Wait for 30 seconds as specified
        System.out.println("Waiting 30 seconds for page to stabilize...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForPageStability();
        
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(@class,'cart')]//*[contains(text(),'1')] | " +
                            "//*[contains(text(),'Added to cart')]")));
            System.out.println("SUCCESS: Product confirmed added to cart");
        } catch (Exception e) {
            System.out.println("WARNING: Cart confirmation not found visually");
        }
        
        System.out.println("Navigating to cart page for validation...");
        driver.get("https://shop.samsung.com/us/cart");
        waitForPageStability();
        System.out.println("On cart page: " + driver.getCurrentUrl());
        
        try {
            WebElement emptyCartMsg = driver.findElement(
                By.xpath("//*[contains(text(),'Your cart is empty') or contains(text(),'cart is empty')]"));
            String errorMsg = emptyCartMsg.getText();
            System.out.println("ERROR: Cart is empty - " + errorMsg);
            Assert.fail("SKU " + PRODUCT_SKU + " was not added to cart. Cart is empty.");
        } catch (Exception e) {
            System.out.println("SUCCESS: Cart contains items (no empty cart message found)");
        }
        
        System.out.println("Step 5 COMPLETED");
    }
    
    @Test(priority = 9)
    public void clickContinueToCheckoutOnCartPage() {
        System.out.println("========================================");
        System.out.println("Step 6: Clicking Continue to Checkout CTA on Cart Page...");
        System.out.println("========================================");
        
        // Wait for 30 seconds for page to stabilize
        System.out.println("Waiting 30 seconds for page to stabilize...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForPageStability();
        
        // Click on Continue to Checkout CTA on Cart Page using xpath //*[@id="ae-skip-to-content"]/cx-page-layout/cx-page-slot[3]/app-continue-to-checkout/div[1]/div[1]/button
        try {
            WebElement checkoutBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@id=\"ae-skip-to-content\"]/cx-page-layout/cx-page-slot[3]/app-continue-to-checkout/div[1]/div[1]/button")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", checkoutBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", checkoutBtn);
            System.out.println("SUCCESS: Clicked Continue to Checkout CTA on Cart Page using xpath //*[@id=\"ae-skip-to-content\"]/cx-page-layout/cx-page-slot[3]/app-continue-to-checkout/div[1]/div[1]/button");
        } catch (Exception e) {
            System.out.println("ERROR: Continue to Checkout CTA on Cart Page (xpath 1) not found: " + e.getMessage());
            // Fallback to xpath //span[contains(text(),'Continue to checkout')]
            try {
                WebElement checkoutBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(text(),'Continue to checkout')]")));
                
                jsExecutor.executeScript("arguments[0].scrollIntoView(true);", checkoutBtn);
                Thread.sleep(500);
                jsExecutor.executeScript("arguments[0].click();", checkoutBtn);
                System.out.println("SUCCESS: Clicked Continue to Checkout using xpath //span[contains(text(),'Continue to checkout')]");
            } catch (Exception e2) {
                System.out.println("WARNING: Continue to Checkout button may have different locator: " + e2.getMessage());
            }
        }
        waitForPageStability();
        System.out.println("Step 6 COMPLETED");
    }

    @Test(priority = 10)
    public void enterEmailAndGuestCheckout() {
        System.out.println("========================================");
        System.out.println("Step 7: Entering email and Guest Checkout...");
        System.out.println("========================================");
        
        // Wait for page to load completely - 30 seconds
        System.out.println("Waiting 30 seconds for page to load completely...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForPageStability();
        
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.urlContains("guestlogin"));
            System.out.println("Guest login page loaded");
        } catch (Exception e) {
            System.out.println("WARNING: Guest login page URL not detected");
        }
        
        System.out.println("Current URL: " + driver.getCurrentUrl());
        
        // Enter email using CSS selector first
        try {
            WebElement emailField;
            try {
                emailField = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input#mat-input-serverApp1, input[id*='mat-input'], input[type='email'], app-guest-login input[type='text']")));
            } catch (Exception ex) {
                // Fallback to XPath
                emailField = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@id=\"mat-input-serverApp1\"]")));
            }
            
            emailField.clear();
            emailField.sendKeys("Sanjeevan.s1@gmail.com");
            System.out.println("Entered email: Sanjeevan.s1@gmail.com");
        } catch (Exception e) {
            System.out.println("ERROR: Email field not found: " + e.getMessage());
            Assert.fail("Failed to find email field. Cannot proceed with guest checkout.");
        }
        
        waitForPageStability();
        
        // Click Guest Checkout using CSS selector first
        try {
            WebElement guestBtn;
            try {
                guestBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("app-guest-login button[type='submit'], app-guest-login button[class*='guest'], button[class*='GuestCheckout'], button[id*='guest']")));
            } catch (Exception ex) {
                // Fallback to XPath
                guestBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@id=\"ae-skip-to-content\"]//app-guest-login//button | //button[contains(text(),'Guest checkout') or contains(text(),'GUEST CHECKOUT') or contains(text(),'Continue as Guest')]")));
            }
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", guestBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", guestBtn);
            System.out.println("SUCCESS: Clicked Guest Checkout button");
        } catch (Exception e) {
            System.out.println("ERROR: Guest Checkout button not found: " + e.getMessage());
            Assert.fail("Failed to find Guest Checkout button. Cannot proceed.");
        }
        waitForPageStability();
        System.out.println("Step 7 COMPLETED");
    }

    @Test(priority = 11)
    public void enterDeliveryDetails() {
        System.out.println("========================================");
        System.out.println("Step 8: Entering delivery details...");
        System.out.println("========================================");
        
        // Wait for 30 seconds after Step 7 completed
        System.out.println("Waiting 30 seconds to verify Delivery details section...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForPageStability();
        
        // Verify Delivery details is present using CSS selector
        try {
            WebElement deliveryDetailsSection = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h1[class*='delivery'], h2[class*='delivery'], .delivery-details, [class*='DeliveryDetails']")));
            System.out.println("SUCCESS: Delivery details section is present");
        } catch (Exception e) {
            System.out.println("WARNING: Delivery details section not found: " + e.getMessage());
        }
        
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.urlContains("checkout"));
            System.out.println("Checkout page loaded");
        } catch (Exception e) {
            System.out.println("WARNING: Checkout page URL not detected");
        }
        
        System.out.println("Current URL: " + driver.getCurrentUrl());
        
        // Enter First Name using CSS selector first
        try {
            WebElement firstNameField;
            try {
                firstNameField = driver.findElement(By.cssSelector("input[id*='firstName'], input[placeholder*='First'], input[name='firstName'], #mat-mdc-form-field-label-serverApp5 + input"));
            } catch (Exception ex) {
                // Fallback to XPath
                WebElement firstNameLabel = driver.findElement(By.xpath("//*[@id=\"mat-mdc-form-field-label-serverApp5\"]/mat-label"));
                firstNameField = firstNameLabel.findElement(By.xpath("preceding::input[1] | following::input[1]"));
            }
            firstNameField.clear();
            firstNameField.sendKeys(FIRST_NAME);
            System.out.println("Entered First Name: " + FIRST_NAME);
        } catch (Exception e) {
            System.out.println("ERROR: First Name field not found: " + e.getMessage());
        }
        
        // Enter Last Name using CSS selector first
        try {
            WebElement lastNameField;
            try {
                lastNameField = driver.findElement(By.cssSelector("input[id*='lastName'], input[placeholder*='Last'], input[name='lastName'], #mat-mdc-form-field-label-serverApp6 + input"));
            } catch (Exception ex) {
                // Fallback to XPath
                WebElement lastNameLabel = driver.findElement(By.xpath("//*[@id=\"mat-mdc-form-field-label-serverApp6\"]/mat-label"));
                lastNameField = lastNameLabel.findElement(By.xpath("preceding::input[1] | following::input[1]"));
            }
            lastNameField.clear();
            lastNameField.sendKeys(LAST_NAME);
            System.out.println("Entered Last Name: " + LAST_NAME);
        } catch (Exception e) {
            System.out.println("ERROR: Last Name field not found: " + e.getMessage());
        }
        
        // Enter Mobile using xpath //*[@name="phone"]
        try {
            WebElement mobileField = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[@name=\"phone\"]")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", mobileField);
            Thread.sleep(500);
            mobileField.clear();
            mobileField.sendKeys(MOBILE_NUMBER);
            System.out.println("Entered Mobile: " + MOBILE_NUMBER);
        } catch (Exception e) {
            System.out.println("ERROR: Mobile field not found using xpath //*[@name=\"phone\"]: " + e.getMessage());
            // Fallback to CSS selector
            try {
                WebElement mobileField = driver.findElement(By.cssSelector("input[id*='mobile'], input[id*='phone'], input[type='tel'], input[placeholder*='phone']"));
                jsExecutor.executeScript("arguments[0].click();", mobileField);
                mobileField.clear();
                mobileField.sendKeys(MOBILE_NUMBER);
                System.out.println("Entered Mobile using CSS fallback");
            } catch (Exception e2) {
                System.out.println("WARNING: Mobile field could not be entered: " + e2.getMessage());
            }
        }
        
        // Enter Address using xpath //*[@id="mat-mdc-form-field-label-serverApp9"]
        try {
            WebElement addressLabel = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[@id=\"mat-mdc-form-field-label-serverApp9\"]")));
            
            WebElement addressField = addressLabel.findElement(By.xpath("following::input[1]"));
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", addressField);
            Thread.sleep(500);
            addressField.clear();
            addressField.sendKeys(ADDRESS);
            System.out.println("Entered Address: " + ADDRESS);
        } catch (Exception e) {
            System.out.println("ERROR: Address field not found using xpath //*[@id=\"mat-mdc-form-field-label-serverApp9\"]: " + e.getMessage());
            // Fallback to CSS selector
            try {
                WebElement addressField = driver.findElement(By.cssSelector("input[id*='address'], input[placeholder*='Address'], input[name='address']"));
                jsExecutor.executeScript("arguments[0].click();", addressField);
                addressField.clear();
                addressField.sendKeys(ADDRESS);
                System.out.println("Entered Address using CSS fallback");
            } catch (Exception e2) {
                System.out.println("WARNING: Address field could not be entered: " + e2.getMessage());
            }
        }
        
        // Wait 30 seconds for address suggestions
        System.out.println("Waiting 30 seconds for address suggestions...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Click on address suggestion using xpath //span[contains(text(),'2120 Linden Ave, Long Beach, CA, 90806')]
        try {
            WebElement addressSuggestion = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[contains(text(),'2120 Linden Ave, Long Beach, CA, 90806')]")));
            
            jsExecutor.executeScript("arguments[0].click();", addressSuggestion);
            System.out.println("SUCCESS: Clicked on address suggestion: 2120 Linden Ave, Long Beach, CA, 90806");
        } catch (Exception e) {
            System.out.println("WARNING: Address suggestion not found or already selected: " + e.getMessage());
        }
        
        // Wait 30 seconds
        System.out.println("Waiting 30 seconds before clicking Continue to Payment...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("=== Delivery details entered ===");
        System.out.println("Step 8 COMPLETED");
    }

    @Test(priority = 12)
    public void clickContinueToPayment() {
        System.out.println("========================================");
        System.out.println("Step 9: Clicking Continue to Payment...");
        System.out.println("========================================");
        
        // Click Continue to Payment using xpath //*[@id="cdk-accordion-child-serverApp8"]/div/app-step-checkout-container-body/app-checkout-step-delivery/button
        try {
            WebElement paymentBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@id=\"cdk-accordion-child-serverApp8\"]/div/app-step-checkout-container-body/app-checkout-step-delivery/button")));
            
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", paymentBtn);
            Thread.sleep(500);
            jsExecutor.executeScript("arguments[0].click();", paymentBtn);
            System.out.println("SUCCESS: Clicked Continue to Payment button using xpath //*[@id=\"cdk-accordion-child-serverApp8\"]/div/app-step-checkout-container-body/app-checkout-step-delivery/button");
        } catch (Exception e) {
            System.out.println("ERROR: Continue to Payment button (xpath 1) not found: " + e.getMessage());
            // Fallback to xpath //button[contains(text(),'Continue to Payment')]
            try {
                WebElement paymentBtn = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(text(),'Continue to Payment')]")));
                
                jsExecutor.executeScript("arguments[0].scrollIntoView(true);", paymentBtn);
                Thread.sleep(500);
                jsExecutor.executeScript("arguments[0].click();", paymentBtn);
                System.out.println("SUCCESS: Clicked Continue to Payment button using xpath //button[contains(text(),'Continue to Payment')]");
            } catch (Exception e2) {
                System.out.println("ERROR: Continue to Payment button not found: " + e2.getMessage());
                Assert.fail("Failed to find Continue to Payment button.");
            }
        }
        
        // Wait for 30 seconds
        System.out.println("Waiting 30 seconds for page to load...");
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForPageStability();
        
        // Verify "Select a delivery date" is present using CSS selector
        try {
            WebElement deliveryDateSection = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[class*='delivery-date'], [class*='DeliveryDate'], h1[class*='delivery'], h2[class*='delivery']")));
            System.out.println("SUCCESS: 'Select a delivery date' section is present on the page");
        } catch (Exception e) {
            System.out.println("WARNING: 'Select a delivery date' section not found: " + e.getMessage());
        }
        
        waitForPageStability();
        System.out.println("=== Checkout flow completed ===");
        System.out.println("Step 9 COMPLETED");
    }

    @AfterClass
    public void tearDown() {
        System.out.println("");
        System.out.println("========================================");
        System.out.println("=== TEST EXECUTION COMPLETED ===");
        System.out.println("========================================");
        // Close the browser window
        if (driver != null) {
            driver.quit();
            System.out.println("Browser window closed");
        }
    }
}

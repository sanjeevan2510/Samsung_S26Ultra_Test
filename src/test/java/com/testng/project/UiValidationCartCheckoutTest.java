package com.testng.project;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * UI Validation for Samsung Cart and Checkout Flow
 */
public class UiValidationCartCheckoutTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    private Process recordingProcess;
    private String sessionTimestamp;

    private static final String RESULTS_DIR = "test-results";
    private static final String RECORDINGS_DIR = RESULTS_DIR + "/recordings";
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    private static final String PRODUCT_URL = "https://www.samsung.com/us/smartphones/galaxy-s26-ultra/buy/galaxy-s26-ultra-512gb-unlocked-sku-sm-s948uzvexaa/";
    private static final String EMAIL = "Sanjeevan@gmail.com";
    private static final String FIRST_NAME = "Sanjeevan";
    private static final String LAST_NAME = "S";
    private static final String MOBILE = "9828486568";
    private static final String ADDRESS = "2120 linden ave";
    private static final String ZIPCODE = "90806";

    @BeforeClass
    public void setup() throws Exception {
        sessionTimestamp = LocalDateTime.now().format(TIMESTAMP);
        
        java.nio.file.Files.createDirectories(java.nio.file.Paths.get(RECORDINGS_DIR));
        
        startScreenRecording();
        
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--user-data-dir=/tmp/selenium-profile-" + sessionTimestamp);
        options.addArguments("--start-maximized", "--disable-notifications", 
            "--disable-popup-blocking", "--no-sandbox", "--disable-dev-shm-usage",
            "--disable-gpu", "--disable-infobars", "--ozone-platform=x11");
        
        driver = WebDriverManager.chromedriver().capabilities(options).create();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        js = (JavascriptExecutor) driver;
        driver.manage().deleteAllCookies();
        System.out.println("=== New Session Started: " + sessionTimestamp + " ===");
    }

    private void startScreenRecording() throws Exception {
        String recordingFile = RECORDINGS_DIR + "/ui_validation_" + sessionTimestamp + ".webm";
        ProcessBuilder pb = new ProcessBuilder(
            "ffmpeg", "-y",
            "-f", "x11grab",
            "-video_size", "1366x768",
            "-framerate", "15",
            "-i", ":0",
            "-c:v", "libvpx-vp9",
            "-b:v", "2M",
            "-pix_fmt", "yuv420p",
            recordingFile
        );
        pb.redirectErrorStream(true);
        pb.redirectOutput(new File("/tmp/ffmpeg_ui_recording.log"));
        recordingProcess = pb.start();
        Thread.sleep(1000);
        System.out.println("=== Screen Recording Started (webm): " + recordingFile + " ===");
    }

    private void stopScreenRecording() throws Exception {
        if (recordingProcess != null && recordingProcess.isAlive()) {
            recordingProcess.destroy();
            Thread.sleep(1000);
            recordingProcess.destroyForcibly();
            System.out.println("=== Screen Recording Stopped ===");
        }
    }

    @AfterClass
    public void tearDown() throws Exception {
        stopScreenRecording();
        if (driver != null) {
            driver.quit();
        }
        System.out.println("\n=== UI VALIDATION COMPLETED ===");
        System.out.println("Recording saved in: " + RECORDINGS_DIR);
    }

    @Test(priority = 1)
    public void step1_launchProductPage() {
        System.out.println("Step 1: Launching product page...");
        driver.get(PRODUCT_URL);
        waitForPageLoad();
        System.out.println("Step 1 Complete: On " + driver.getCurrentUrl());
    }

    @Test(priority = 2)
    public void step2_closePopup() {
        System.out.println("Step 2: Closing popup...");
        try {
            WebElement closeBtn = waitForElement(
                "//*[@id=\"truste-consent-button\"]/img",
                "//button[contains(@class,'close') or @aria-label='Close' or @title='Close']",
                "//button[.//*[contains(text(),'Close')]]"
            );
            js.executeScript("arguments[0].click();", closeBtn);
            System.out.println("Popup closed successfully");
            waitForPageLoad();
        } catch (Exception e) {
            System.out.println("No popup found, continuing...");
        }
        System.out.println("Step 2 Complete: On " + driver.getCurrentUrl());
    }

    @Test(priority = 3)
    public void step3_select512GBVariant() {
        System.out.println("Step 3: Selecting 512GB variant...");
        WebElement variant512 = waitForElement(
            "//*[@id=\"device_info\"]/div[3]/div",
            "//*[@id=\"device_info\"]/div[2]/div",
            "//*[contains(text(),'512GB')]",
            "//label[contains(.,'512GB')]",
            "//div[contains(.,'512GB') and contains(@class,'option')]"
        );
        js.executeScript("arguments[0].click();", variant512);
        System.out.println("512GB variant selected");
        waitForPageLoad();
        System.out.println("Step 3 Complete");
    }

    @Test(priority = 4)
    public void step4_selectNoTradeIn() {
        System.out.println("Step 4: Selecting No Trade-in...");
        WebElement tradeInOption = waitForElement(
            "//*[@id=\"card-option\"]/div",
            "//*[contains(text(),'Trade-in')]",
            "//label[contains(.,'Trade-in')]"
        );
        js.executeScript("arguments[0].click();", tradeInOption);
        System.out.println("Trade-in option accessed");
        waitForPageLoad();
        
        WebElement noTradeIn = waitForElement(
            "//label[contains(.,'No') and contains(@class,'radio')]",
            "//div[contains(text(),'No trade-in')]",
            "//span[contains(text(),'No, thanks')]",
            "//*[contains(text(),'No') and contains(@class,'option')]"
        );
        js.executeScript("arguments[0].click();", noTradeIn);
        System.out.println("No Trade-in selected");
        waitForPageLoad();
        System.out.println("Step 4 Complete");
    }

    @Test(priority = 5)
    public void step5_selectNoCoverage() {
        System.out.println("Step 5: Selecting No Coverage...");
        WebElement noCoverage = waitForElement(
            "//label[contains(.,'No') and contains(@class,'radio')]",
            "//div[contains(text(),'No coverage')]",
            "//*[contains(text(),'No coverage')]",
            "//*[contains(text(),'Skip') and contains(@class,'option')]"
        );
        js.executeScript("arguments[0].click();", noCoverage);
        System.out.println("No Coverage selected");
        waitForPageLoad();
        System.out.println("Step 5 Complete");
    }

    @Test(priority = 6)
    public void step6_clickContinueFirst() {
        System.out.println("Step 6: Clicking Continue CTA (first time)...");
        WebElement continueBtn = waitForElement(
            "//button[contains(text(),'Continue')]",
            "//button[contains(text(),'CONTINUE')]",
            "//a[contains(text(),'Continue')]"
        );
        js.executeScript("arguments[0].click();", continueBtn);
        waitForPageLoad();
        System.out.println("Step 6 Complete");
    }

    @Test(priority = 7)
    public void step7_clickContinueSecond() {
        System.out.println("Step 7: Clicking Continue CTA (right side corner)...");
        WebElement continueBtn = waitForElement(
            "(//button[contains(text(),'Continue')])[last()]",
            "//button[contains(text(),'Continue')]",
            "//button[contains(text(),'CONTINUE')]"
        );
        js.executeScript("arguments[0].click();", continueBtn);
        waitForPageLoad();
        System.out.println("Step 7 Complete");
    }

    @Test(priority = 8)
    public void step8_clickContinueToCheckoutPopup() {
        System.out.println("Step 8: Clicking Continue to Checkout CTA in popup...");
        WebElement checkoutBtn = waitForElement(
            "//button[contains(text(),'Continue to Checkout')]",
            "//button[contains(text(),'Checkout')]",
            "//a[contains(text(),'Checkout')]"
        );
        js.executeScript("arguments[0].click();", checkoutBtn);
        waitForPageLoad();
        System.out.println("Step 8 Complete");
    }

    @Test(priority = 9)
    public void step9_verifyCartPage() {
        System.out.println("Step 9: Verifying cart page...");
        wait.until(ExpectedConditions.urlContains("shop.samsung.com"));
        Assert.assertTrue(driver.getCurrentUrl().contains("shop.samsung.com"),
            "Not on shop.samsung.com. Current: " + driver.getCurrentUrl());
        System.out.println("Step 9 Complete: On " + driver.getCurrentUrl());
    }

    @Test(priority = 10)
    public void step10_scrollAndClickCheckout() {
        System.out.println("Step 10: Scrolling and clicking Continue to Checkout...");
        js.executeScript("window.scrollBy(0, 500);");
        WebElement checkoutBtn = waitForElement(
            "//button[contains(text(),'Continue to Checkout')]",
            "//button[contains(text(),'Checkout')]",
            "//a[contains(text(),'Checkout')]"
        );
        js.executeScript("arguments[0].click();", checkoutBtn);
        waitForPageLoad();
        System.out.println("Step 10 Complete");
    }

    @Test(priority = 11)
    public void step11_verifyGuestLoginPage() {
        System.out.println("Step 11: Verifying guest login page...");
        wait.until(ExpectedConditions.urlContains("guestlogin"));
        Assert.assertTrue(driver.getCurrentUrl().contains("guestlogin"),
            "Not on guest login page. Current: " + driver.getCurrentUrl());
        System.out.println("Step 11 Complete: On " + driver.getCurrentUrl());
    }

    @Test(priority = 12)
    public void step12_enterEmail() {
        System.out.println("Step 12: Entering email...");
        WebElement emailField = waitForElement(
            "//input[@type='email']",
            "//input[@name='email']",
            "//input[contains(@placeholder,'Email')]"
        );
        emailField.clear();
        emailField.sendKeys(EMAIL);
        System.out.println("Email entered: " + EMAIL);
        System.out.println("Step 12 Complete");
    }

    @Test(priority = 13)
    public void step13_clickGuestCheckout() {
        System.out.println("Step 13: Clicking Guest Checkout CTA...");
        WebElement guestBtn = waitForElement(
            "//button[contains(text(),'Guest checkout')]",
            "//button[contains(text(),'Guest Checkout')]",
            "//button[contains(text(),'Continue as Guest')]",
            "//button[contains(text(),'Continue')]"
        );
        js.executeScript("arguments[0].click();", guestBtn);
        waitForPageLoad();
        System.out.println("Step 13 Complete");
    }

    @Test(priority = 14)
    public void step14_verifyCheckoutAndEnterDeliveryDetails() throws Exception {
        System.out.println("Step 14: Verifying checkout page and entering delivery details...");
        wait.until(ExpectedConditions.urlContains("checkout"));
        Assert.assertTrue(driver.getCurrentUrl().contains("checkout"),
            "Not on checkout page. Current: " + driver.getCurrentUrl());
        System.out.println("On checkout page: " + driver.getCurrentUrl());
        
        enterField("firstName", FIRST_NAME);
        enterField("lastName", LAST_NAME);
        enterField("phone", MOBILE);
        enterField("address1", ADDRESS);
        
        Thread.sleep(500);
        try {
            WebElement firstAddress = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@class,'address')]//li[1] | //ul[contains(@class,'autocomplete')]//li[1]")));
            js.executeScript("arguments[0].click();", firstAddress);
            System.out.println("First address suggestion selected");
        } catch (Exception e) {
            System.out.println("Address suggestion handled");
        }
        
        enterField("zipCode", ZIPCODE);
        
        try {
            WebElement state = driver.findElement(By.cssSelector("select[name='state']"));
            state.sendKeys("CA");
            System.out.println("State: CA selected");
        } catch (Exception e) {
            System.out.println("State handled");
        }
        
        try {
            WebElement city = driver.findElement(By.cssSelector("input[name='city']"));
            city.clear();
            city.sendKeys("Long Beach");
            System.out.println("City: Long Beach entered");
        } catch (Exception e) {
            System.out.println("City handled");
        }
        
        System.out.println("Step 14 Complete: Delivery details entered");
    }

    @Test(priority = 15)
    public void step15_clickContinueToPayment() {
        System.out.println("Step 15: Clicking Continue to Payment CTA...");
        WebElement paymentBtn = waitForElement(
            "//button[contains(text(),'Continue to Payment')]",
            "//button[contains(text(),'Continue')]",
            "//button[contains(text(),'Payment')]"
        );
        js.executeScript("arguments[0].click();", paymentBtn);
        waitForPageLoad();
        System.out.println("Step 15 Complete: Checkout flow finished");
        System.out.println("Final URL: " + driver.getCurrentUrl());
    }

    private void waitForPageLoad() {
        wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete'"));
    }

    private WebElement waitForElement(String... xpaths) {
        for (String xpath : xpaths) {
            try {
                return wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
            } catch (Exception e) {
                // Try next xpath
            }
        }
        throw new RuntimeException("Failed to find element with any of the provided XPaths");
    }

    private void enterField(String fieldName, String value) {
        String[] selectors = {
            "input[name='" + fieldName + "']",
            "input[id='" + fieldName + "']",
            "input[autocomplete='" + fieldName + "']"
        };
        for (String selector : selectors) {
            try {
                WebElement field = driver.findElement(By.cssSelector(selector));
                field.clear();
                field.sendKeys(value);
                System.out.println("Entered " + fieldName + ": " + value);
                return;
            } catch (Exception e) { /* try next */ }
        }
        try {
            WebElement field = driver.findElement(
                By.xpath("//input[contains(@name,'" + fieldName + "') or contains(@id,'" + fieldName + "')]"));
            field.clear();
            field.sendKeys(value);
            System.out.println("Entered " + fieldName + ": " + value + " (XPath)");
        } catch (Exception e) {
            throw new RuntimeException("Failed to enter field: " + fieldName, e);
        }
    }
}

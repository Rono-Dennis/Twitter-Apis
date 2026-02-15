package com.example.twitterapi.FinalFramework;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.Random;
public class XBrowserPoster {
    private WebDriver driver;
    private WebDriverWait wait;
    public XBrowserPoster() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        // Make it less detectable (but still risky)
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }
    public void login(String username, String password) throws InterruptedException {
        driver.get("https://x.com/i/flow/login");
        // Wait for username field (often changes; inspect current page)
        WebElement usernameField = wait.until(ExpectedConditions.elementToBeClickable(By.name("text")));
        usernameField.sendKeys(username);
        usernameField.sendKeys(Keys.ENTER);
        // Sometimes phone/email verification step – handle if appears
        Thread.sleep(3000 + new Random().nextInt(2000)); // Human delay
        // Password field
        WebElement passwordField = wait.until(ExpectedConditions.elementToBeClickable(By.name("password")));
        passwordField.sendKeys(password);
        passwordField.sendKeys(Keys.ENTER);
        // Wait for home page / skip any extra steps (e.g., "Use current location?")
        wait.until(ExpectedConditions.urlContains("home"));
        Thread.sleep(5000 + new Random().nextInt(5000)); // Mimic human
    }
    public void replyToTweet(String tweetUrl, String replyText) throws InterruptedException {
        driver.get(tweetUrl);

        // Wait for reply button (inspect current X DOM – class names change!)
        WebElement replyButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='reply']") // Common selector in 2026; verify!
        ));
        replyButton.click();
        // Reply box
        WebElement replyBox = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='ocf_ComposerInput']") // or [role='textbox']
        ));
        Thread.sleep(2000 + new Random().nextInt(3000));
        replyBox.sendKeys(replyText);
        Thread.sleep(1000 + new Random().nextInt(2000));
        // Post button
        WebElement postButton = driver.findElement(By.cssSelector("[data-testid='ocf_tweetButton']")); // Verify selector!
        postButton.click();
        Thread.sleep(5000); // Wait for post to go through
    }
    public void close() {
        if (driver != null) driver.quit();
    }
}
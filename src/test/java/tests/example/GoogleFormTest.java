package tests.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.*;

class Participant {
    String email, name, team, college, suggestion;

    public Participant(String email, String name, String team, String college, String suggestion) {
        this.email = email;
        this.name = name;
        this.team = team;
        this.college = college;
        this.suggestion = suggestion;
    }
}

public class GoogleFormTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void fillGoogleForm() {

List<Participant> participants = Arrays.asList(

    new Participant("maitreyeenrane@gmail.com", "Maitreyee Rane", "AlphaBytes",
            "PCCOER", "Event management can be little more smooth")
);

        for (Participant p : participants) {

            driver.get("https://forms.gle/JmJn1QeTZqwF6wu46");
            
            // Wait for form to load
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("form")));

            JavascriptExecutor js = (JavascriptExecutor) driver;

            // ===== EMAIL =====
            WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@data-params, 'Participate Email Id')]//input")));
            emailField.sendKeys(p.email);
            emailField.sendKeys(Keys.TAB);

            // Handle invalid email
            try {
                // Short wait for error message to potentially appear
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofMillis(1500));
                WebElement errorMsg = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'Enter the correct email address')]")));

                if (errorMsg.isDisplayed()) {
                    emailField.sendKeys(Keys.CONTROL + "a");
                    emailField.sendKeys(Keys.BACK_SPACE);

                    String fixedEmail = p.name.replaceAll(" ", "").toLowerCase() + "@gmail.com";
                    emailField.sendKeys(fixedEmail);
                    emailField.sendKeys(Keys.TAB);
                    System.out.println("Fixed Email: " + fixedEmail);
                }
            } catch (TimeoutException e) {
                // No error displayed
            }

            // ===== NAME =====
            fillText(By.xpath("//div[contains(@data-params, 'Participate Name')]//input"), p.name);

            // ===== TEAM =====
            fillText(By.xpath("//div[contains(@data-params, 'Participate Team Name')]//input"), p.team);

            // ===== COLLEGE =====
            fillText(By.xpath("//div[contains(@data-params, 'Participate College Name')]//input"), p.college);

            // ===== RADIO BUTTONS =====
            List<WebElement> radioGroups = driver.findElements(By.xpath("//div[@role='listitem' and .//div[@role='radio']]"));

            for (WebElement group : radioGroups) {
                List<WebElement> options = group.findElements(By.xpath(".//div[@role='radio']"));
                if (options.size() >= 5) {
                    double r = Math.random();
                    int choice;
                    if (r < 0.40) choice = 0;        // Rating 5
                    else if (r < 0.75) choice = 1;   // Rating 4
                    else if (r < 0.85) choice = 2;   // Rating 3
                    else if (r < 0.93) choice = 3;   // Rating 2
                    else choice = 4;                 // Rating 1

                    WebElement element = options.get(choice);
                    js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
                    wait.until(ExpectedConditions.elementToBeClickable(element));
                    js.executeScript("arguments[0].click();", element);
                }
            }
        
fillText(By.xpath("//div[contains(.,'Any Suggestion')]//textarea"), p.suggestion);
            // ===== SUBMIT =====
            WebElement submit = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[text()='Submit']/ancestor::div[@role='button']")));
            js.executeScript("arguments[0].click();", submit);

            // ===== NEXT RESPONSE =====
            try {
                WebElement next = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[text()='Submit another response']")));
                next.click();
            } catch (Exception e) {
                // Maybe not present or already on next page
            }
        }
    }

    private void fillText(By locator, String text) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", field);
        field.sendKeys(Keys.CONTROL + "a");
        field.sendKeys(Keys.BACK_SPACE);
        field.sendKeys(text);
        }

    @AfterMethod
    public void teardown() {
        driver.quit();
    }
}
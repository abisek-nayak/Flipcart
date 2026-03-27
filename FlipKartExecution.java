package implemetingPOMClass;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.*;

public class FlipKartExecution {

    public static void main(String[] args) throws InterruptedException, IOException {

        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        driver.get("https://www.flipkart.com/");

        // Close popup
        try {
            driver.findElement(By.xpath("//span[@role='button']")).click();
        } catch (Exception e) {}

        // Search
        driver.findElement(By.xpath("//input[@type='text']")).sendKeys("Bluetooth Speakers");
        driver.findElement(By.xpath("//button[@type='submit']")).click();

        // Filter Brand
        driver.findElement(By.xpath("//div[text()='Brand']")).click();
        driver.findElement(By.xpath("//div[text()='boAt']/preceding-sibling::div")).click();

        // Scroll to rating
        WebElement rating = driver.findElement(By.xpath("//div[text()='4★ & above']/preceding-sibling::div"));
        new Actions(driver).scrollToElement(rating).perform();

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(rating)).click();

        Thread.sleep(2000);

        // Sort
        driver.findElement(By.xpath("//div[text()='Price -- Low to High']")).click();

        Thread.sleep(2000);

        // Open first product
        driver.findElement(By.xpath("(//a[@target='_blank'])[1]")).click();

        String parent = driver.getWindowHandle();
        Set<String> allWindows = driver.getWindowHandles();

        for (String win : allWindows) {
            if (!win.equals(parent)) {
                driver.switchTo().window(win);
                break;
            }
        }

        // Offers
        List<WebElement> offers = driver.findElements(By.xpath("//div[text()='Apply']"));
        if (!offers.isEmpty()) {
            System.out.println("Total offers: " + offers.size());
        }

        // Check Add to Cart safely
        List<WebElement> addCartList = driver.findElements(
                By.xpath("//button[contains(.,'Add to cart')]")
        );

        boolean notDeliverable = driver.findElements(
                By.xpath("//*[contains(text(),'Not deliverable')]")
        ).size() > 0;

        boolean notifyMe = driver.findElements(
                By.xpath("//*[contains(text(),'Notify Me')]")
        ).size() > 0;

        boolean outOfStock = driver.findElements(
                By.xpath("//*[contains(text(),'Out of stock')]")
        ).size() > 0;

        if (!addCartList.isEmpty()) {

            WebElement addToCart = addCartList.get(0);

            if (addToCart.isDisplayed() && addToCart.isEnabled()
                    && !notDeliverable && !notifyMe && !outOfStock) {

               
                addToCart.click();

                driver.findElement(By.xpath("//span[text()='Cart']")).click();

                TakesScreenshot ts = (TakesScreenshot) driver;
                File src = ts.getScreenshotAs(OutputType.FILE);
                FileHandler.copy(src, new File("./errorshots/cart_result.png"));

                System.out.println("Product added to cart");

            } else {

      
                System.out.println("Product unavailable — could not be added to cart.");

                TakesScreenshot ts = (TakesScreenshot) driver;
                File src = ts.getScreenshotAs(OutputType.FILE);
                FileHandler.copy(src, new File("./errorshots/result.png"));
            }

        } else {


            System.out.println("Product unavailable — could not be added to cart.");

            TakesScreenshot ts = (TakesScreenshot) driver;
            File src = ts.getScreenshotAs(OutputType.FILE);
            FileHandler.copy(src, new File("./errorshots/result.png"));
        }

        driver.quit();
    }
}
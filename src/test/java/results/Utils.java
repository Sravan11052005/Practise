package results;


import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class Utils {

    //it will wait untill the page is ready.
    public static void waitForPageReady(WebDriver driver, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(
                    d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
        } catch (Exception ignored) {
        }
    }

    //it will wait for given expected condition.
    public static <T> void waitFor(WebDriver driver, int seconds, ExpectedCondition<T> condition) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(condition);
        } catch (Exception ignored) {
        }
    }

    // For bringing the page center
    public static void scrollIntoView(WebDriver driver, org.openqa.selenium.WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    //for page scroll down.
    public static void scrollDown(WebDriver driver, int pixels) {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, " + pixels + ");");
    }

    //it will move top of the page.
    public static void scrollToTop(WebDriver driver) {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo({top: 0, behavior: 'smooth'});");
    }
}

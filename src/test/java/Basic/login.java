package Basic;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class login {

    private static void waitForPageReady(WebDriver driver, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(
                    d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
        } catch (Exception ignored) {}
    }

    private static <T> void waitFor(WebDriver driver, int seconds, ExpectedCondition<T> condition) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(condition);
        } catch (Exception ignored) {}
    }

    public static void main(String[] args) {

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        ExecutorService executor = Executors.newSingleThreadExecutor();

        try {
            driver.manage().window().maximize();
            driver.get("https://www.practo.com/");
            waitForPageReady(driver, 3);

            // ---- login ----
            WebElement loginLink = wait.until(ExpectedConditions.elementToBeClickable(By.name("Practo login")));
            loginLink.click();

            WebElement phoneField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
            phoneField.clear();
            phoneField.sendKeys("7569867284");

            WebElement passwordField = driver.findElement(By.id("password"));
            passwordField.clear();
            passwordField.sendKeys("Kumar@75698672");

            driver.findElement(By.xpath("//button[contains(text(),'Login')]")).click();
            waitForPageReady(driver, 3);

            // ---- location ----
            WebElement locationInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@data-qa-id='omni-searchbox-locality']")));
            locationInput.click();
            waitFor(driver, 2, ExpectedConditions.attributeToBeNotEmpty(locationInput, "value"));

            String targetLocation = "Bangalore";
            locationInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            locationInput.sendKeys(targetLocation);
            waitFor(driver, 2, ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[contains(normalize-space(), '" + targetLocation + "')]")));

            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(normalize-space(), '" + targetLocation + "')]"))).click();
            waitFor(driver, 2, ExpectedConditions.attributeToBe(locationInput, "value", targetLocation));

            // ---- search ----
            String targetSpecialization = "Cardiologist";
            WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@placeholder='Search doctors, clinics, hospitals, etc.']")));
            searchInput.click();
            searchInput.sendKeys(targetSpecialization);
            waitFor(driver, 2, ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[normalize-space()='" + targetSpecialization + "']")));

            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[normalize-space()='" + targetSpecialization + "']"))).click();
            waitForPageReady(driver, 3);

            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//h2[@data-qa-id='doctor_name']")));

            List<WebElement> doctorHeadings = driver.findElements(By.xpath("//h2[contains(@class,'doctor-name')]"));
            int count = Math.min(doctorHeadings.size(), 10);

            String parent = driver.getWindowHandle();

            System.out.println("\n=== Doctor Ratings ===");

            for (int i = 0; i < count; i++) {

                doctorHeadings = driver.findElements(By.xpath("//h2[contains(@class,'doctor-name')]"));
                if (i >= doctorHeadings.size()) break;

                WebElement heading = doctorHeadings.get(i);
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", heading);
                waitFor(driver, 2, ExpectedConditions.visibilityOf(heading));

                String doctorName = heading.getText().trim();
                if (doctorName.isEmpty()) doctorName = "Doctor " + (i + 1);

                try {
                    wait.until(ExpectedConditions.elementToBeClickable(heading)).click();
                } catch (Exception e) {
                    js.executeScript("arguments[0].click();", heading);
                }

                boolean newTabOpened = false;
                String newTabHandle = null;
                try {
                    wait.until(d -> d.getWindowHandles().size() > 1);
                    for (String window : driver.getWindowHandles()) {
                        if (!window.equals(parent)) {
                            newTabHandle = window;
                        }
                    }
                    if (newTabHandle != null) {
                        driver.switchTo().window(newTabHandle);
                        newTabOpened = true;
                    }
                } catch (Exception e) {
                    System.out.println(doctorName + " -> No new tab opened, skipping.");
                }

                if (newTabOpened) {

                    waitForPageReady(driver, 3);
                    js.executeScript("window.scrollBy(0, 400);");

                    String ratingText = null;
                    try {
                        WebElement ratingElement = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                        By.xpath("//span[contains(@class,'c-excellence-rating-display__rating')]")));
                        ratingText = ratingElement.getText().trim();
                    } catch (Exception e) {
                        try {
                            js.executeScript("window.scrollBy(0, 400);");
                            WebElement ratingElement = wait.until(
                                    ExpectedConditions.visibilityOfElementLocated(
                                            By.xpath("//span[contains(@class,'c-excellence-rating-display__rating')]")));
                            ratingText = ratingElement.getText().trim();
                        } catch (Exception e2) {
                            ratingText = null;
                        }
                    }

                    if (ratingText != null) {
                        boolean shortlisted = ratingText.startsWith("5");
                        System.out.println(doctorName + " -> Rating: " + ratingText + " -> Shortlisted: " + (shortlisted ? "Yes" : "No"));
                    } else {
                        System.out.println(doctorName + " -> Rating: Not found -> Shortlisted: No");
                    }

                    final String handleToClose = newTabHandle;
                    Future<?> closeTask = executor.submit(() -> {
                        driver.switchTo().window(handleToClose);
                        driver.close();
                    });

                    try {
                        closeTask.get(3, TimeUnit.SECONDS);
                    } catch (TimeoutException te) {
                        closeTask.cancel(true);
                        System.out.println(doctorName + " -> Tab close timed out, abandoning tab and continuing.");
                    } catch (Exception ex) {
                        System.out.println(doctorName + " -> Tab close threw an error, continuing anyway.");
                    }

                    try {
                        driver.switchTo().window(parent);
                        waitFor(driver, 2, ExpectedConditions.numberOfWindowsToBe(1));
                    } catch (Exception switchEx) {
                        System.out.println("CRITICAL: Could not switch back to parent window. Stopping.");
                        break;
                    }
                }
            }

            // ---- SCROLL BACK TO TOP OF RESULTS PAGE ----
            js.executeScript("window.scrollTo({top: 0, behavior: 'smooth'});");
            waitFor(driver, 2, ExpectedConditions.numberOfWindowsToBe(1));

            // ---- LOGOUT (corrected) ----
            try {
                // click the dropdown trigger div (parent of user_info_top), not just the name span
                WebElement profileTrigger = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[@class='user_info_top']/ancestor::div[contains(@class,'dropdown-toggle')][1]")));
                profileTrigger.click();

                // wait for the dropdown menu to render/become visible
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'nav-dropdown')]")));

                // find "Logout" by visible text, case-insensitive, regardless of tag type
                WebElement logout = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'nav-dropdown')]//*[translate(normalize-space(text()), " +
                                "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='logout']")));
                logout.click();

                waitForPageReady(driver, 3);
                System.out.println("Logged out successfully.");

            } catch (Exception logoutEx) {
                System.out.println("Logout step failed or elements not found: " + logoutEx.getMessage());
            }

        } catch (Exception e) {
            System.out.println("Fatal error: " + e.getMessage());
        } finally {
            executor.shutdownNow();
            driver.quit();
        }
    }
}
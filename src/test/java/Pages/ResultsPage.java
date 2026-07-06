package Pages;

import locators.Locators;
import results.Utils;
import data.TestData;




import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class ResultsPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public ResultsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
        this.js = (JavascriptExecutor) driver;
    }

    public void waitForDoctorListing() {
        wait.until(ExpectedConditions.presenceOfElementLocated(Locators.DOCTOR_NAME_HEADING));
    }

    public int getDoctorCount(int maxCount) {
        List<WebElement> doctorHeadings = driver.findElements(Locators.DOCTOR_NAME_HEADING_LIST);
        return Math.min(doctorHeadings.size(), maxCount);
    }

    // checks rating for one doctor by index, prints result, returns to parent tab
    public void checkDoctorRating(int index, String parentHandle, ExecutorService executor) {

        List<WebElement> doctorHeadings = driver.findElements(Locators.DOCTOR_NAME_HEADING_LIST);
        if (index >= doctorHeadings.size()) return;

        WebElement heading = doctorHeadings.get(index);
        Utils.scrollIntoView(driver, heading);
        Utils.waitFor(driver, TestData.SHORT_WAIT, ExpectedConditions.visibilityOf(heading));

        String doctorName = heading.getText().trim();
        if (doctorName.isEmpty()) doctorName = "Doctor " + (index + 1);

        try {
            wait.until(ExpectedConditions.elementToBeClickable(heading)).click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", heading);
        }

        // wait for new tab and switch to it
        boolean newTabOpened = false;
        String newTabHandle = null;
        try {
            wait.until(d -> d.getWindowHandles().size() > 1);
            for (String window : driver.getWindowHandles()) {
                if (!window.equals(parentHandle)) {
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

        if (!newTabOpened) return;

        Utils.waitForPageReady(driver, TestData.PAGE_LOAD_WAIT);
        Utils.scrollDown(driver, 400);

        String ratingText = readClinicExcellenceRating();

        if (ratingText != null) {
            boolean shortlisted = ratingText.startsWith("5");
            System.out.println(doctorName + " -> Rating: " + ratingText + " -> Shortlisted: " + (shortlisted ? "Yes" : "No"));
        } else {
            System.out.println(doctorName + " -> Rating: Not found -> Shortlisted: No");
        }

        closeTabWithTimeout(newTabHandle, executor, doctorName);

        try {
            driver.switchTo().window(parentHandle);
            Utils.waitFor(driver, TestData.SHORT_WAIT, ExpectedConditions.numberOfWindowsToBe(1));
        } catch (Exception switchEx) {
            System.out.println("CRITICAL: Could not switch back to parent window.");
        }
    }

    private String readClinicExcellenceRating() {
        try {
            WebElement ratingElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(Locators.CLINIC_EXCELLENCE_RATING));
            return ratingElement.getText().trim();
        } catch (Exception e) {
            try {
                Utils.scrollDown(driver, 400);
                WebElement ratingElement = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(Locators.CLINIC_EXCELLENCE_RATING));
                return ratingElement.getText().trim();
            } catch (Exception e2) {
                return null;
            }
        }
    }

    private void closeTabWithTimeout(String handleToClose, ExecutorService executor, String doctorName) {
        Future<?> closeTask = executor.submit(() -> {
            driver.switchTo().window(handleToClose);
            driver.close();
        });

        try {
            closeTask.get(TestData.TAB_CLOSE_TIMEOUT, TimeUnit.SECONDS);
        } catch (TimeoutException te) {
            closeTask.cancel(true);
            System.out.println(doctorName + " -> Tab close timed out, abandoning tab and continuing.");
        } catch (Exception ex) {
            System.out.println(doctorName + " -> Tab close threw an error, continuing anyway.");
        }
    }

    public void logout() {
        try {

            String currentUrl = driver.getCurrentUrl();
            java.net.URL url = new java.net.URL(currentUrl);
            String logoutUrl = url.getProtocol() + "://" + url.getHost() + "/logout";

            driver.get(logoutUrl);
            Utils.waitForPageReady(driver, TestData.PAGE_LOAD_WAIT);
            System.out.println("Logged out successfully.");

        } catch (Exception logoutEx) {
            System.out.println("Logout step failed: " + logoutEx.getMessage());
        }
    }
}
package Pages;

import results.Utils;
import locators.Locators;
import data.TestData;


import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {

    private WebDriver driver;
    private WebDriverWait wait;

    public HomePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void openPractoHomePage() {
        driver.get("https://www.practo.com/");
        Utils.waitForPageReady(driver, TestData.PAGE_LOAD_WAIT);
    }

    public void login(String username, String password) {
        WebElement loginLink = wait.until(ExpectedConditions.elementToBeClickable(Locators.loginlink));
        loginLink.click();

        WebElement phoneField = wait.until(ExpectedConditions.visibilityOfElementLocated(Locators.Mobilenum));
        phoneField.clear();
        phoneField.sendKeys(username);

        WebElement passwordField = driver.findElement(Locators.password);
        passwordField.clear();
        passwordField.sendKeys(password);

        driver.findElement(Locators.clicklogin).click();
        Utils.waitForPageReady(driver, TestData.PAGE_LOAD_WAIT);
    }

    public void searchLocation(String location) {
        WebElement locationInput = wait.until(ExpectedConditions.elementToBeClickable(Locators.LOCATION_INPUT));

        int maxAttempts = 3;
        String actualValue = "";

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            locationInput = wait.until(ExpectedConditions.elementToBeClickable(Locators.LOCATION_INPUT));
            locationInput.click();
            locationInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            locationInput.sendKeys(location);

            // wait for the exact-match suggestion to actually be present before touching it
            Utils.waitFor(driver, TestData.SHORT_WAIT,
                    ExpectedConditions.presenceOfElementLocated(Locators.locationSuggestion(location)));

            try {
                // re-find fresh right before clicking to avoid clicking a stale/leftover element
                WebElement suggestion = wait.until(
                        ExpectedConditions.elementToBeClickable(Locators.locationSuggestion(location)));
                suggestion.click();
            } catch (Exception e) {
                System.out.println("Attempt " + attempt + ": could not click location suggestion (" + e.getMessage() + ")");
                continue;
            }

            Utils.waitFor(driver, TestData.SHORT_WAIT, ExpectedConditions.attributeToBe(locationInput, "value", location));

            actualValue = locationInput.getAttribute("value");
            if (location.equalsIgnoreCase(actualValue.trim())) {
                return; // success
            }

            System.out.println("Attempt " + attempt + ": expected '" + location + "' but field shows '" + actualValue + "', retrying...");
        }

        throw new RuntimeException("Location selection failed after " + maxAttempts
                + " attempts - expected '" + location + "' but field shows '" + actualValue + "'");
    }

    public void searchSpecialization(String specialization) {
        WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(Locators.SEARCH_INPUT));
        searchInput.click();
        searchInput.sendKeys(specialization);
        Utils.waitFor(driver, TestData.SHORT_WAIT,
                ExpectedConditions.presenceOfElementLocated(Locators.specializationSuggestion(specialization)));

        wait.until(ExpectedConditions.elementToBeClickable(Locators.specializationSuggestion(specialization))).click();
        Utils.waitForPageReady(driver, TestData.PAGE_LOAD_WAIT);
    }
}
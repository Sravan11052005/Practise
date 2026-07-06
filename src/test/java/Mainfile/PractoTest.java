package Mainfile;


import Pages.HomePage;
import Pages.ResultsPage;
import data.TestData;
import locators.Locators;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PractoTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private ExecutorService executor;

    private HomePage homePage;
    private ResultsPage resultsPage;


    @BeforeClass
    public void setUpAndLogin() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(TestData.DEFAULT_WAIT));
        executor = Executors.newSingleThreadExecutor();

        homePage = new HomePage(driver, wait);
        resultsPage = new ResultsPage(driver, wait);

        driver.manage().window().maximize();

        homePage.openPractoHomePage();
        homePage.login(TestData.USERNAME, TestData.PASSWORD);
    }


    @Test
    public void searchAndCheckDoctorRatings() {

        homePage.searchLocation(TestData.LOCATION);
        homePage.searchSpecialization(TestData.SPECIALIZATION);

        resultsPage.waitForDoctorListing();
        int count = resultsPage.getDoctorCount(TestData.DOCTOR_COUNT);

        String parentHandle = driver.getWindowHandle();

        System.out.println("\n=== Doctor Ratings ===");
        for (int i = 0; i < count; i++) {
            resultsPage.checkDoctorRating(i, parentHandle, executor);
        }
    }


    @AfterClass
    public void logoutAndTearDown() {
        try {
            resultsPage.logout();
        } finally {
            executor.shutdownNow();
            driver.quit();
        }
    }
}
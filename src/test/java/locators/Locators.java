package locators;



import org.openqa.selenium.By;

public class Locators {

    //for login
    public static final By loginlink = By.name("Practo login");
    public static final By Mobilenum = By.name("username");
    public static final By password = By.id("password");
    public static final By clicklogin = By.xpath("//button[contains(text(),'Login')]");

    //for searching the location
    public static final By LOCATION_INPUT = By.xpath("//input[@data-qa-id='omni-searchbox-locality']");

    public static By locationSuggestion(String location) {
        return By.xpath("//div[contains(normalize-space(), '" + location + "')]");
    }

    // for given specialization
    public static final By SEARCH_INPUT = By.xpath("//input[@placeholder='Search doctors, clinics, hospitals, etc.']");

    public static By specializationSuggestion(String specialization) {
        return By.xpath("//div[normalize-space()='" + specialization + "']");
    }

    // ---- doctor listing page ----
    public static final By DOCTOR_NAME_HEADING = By.xpath("//h2[@data-qa-id='doctor_name']");
    public static final By DOCTOR_NAME_HEADING_LIST = By.xpath("//h2[contains(@class,'doctor-name')]");

    // ---- doctor profile page ----
    public static final By CLINIC_EXCELLENCE_RATING = By.xpath("//span[contains(@class,'c-excellence-rating-display__rating')]");

    // for logout
    public static final By PROFILE_DROPDOWN_TRIGGER =
            By.xpath("//span[@class='user_info_top']/ancestor::div[contains(@class,'dropdown-toggle')][1]");
    public static final By nav_dropdwon = By.xpath("//div[contains(@class,'nav-dropdown')]");
    public static final By logout = By.xpath("//a[@href='/logout']");
}
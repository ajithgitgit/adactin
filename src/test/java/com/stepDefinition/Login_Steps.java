package com.stepDefinition;

import com.baseclass.BaseClass;
import com.pageObjectModel.LoginPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

public class Login_Steps extends BaseClass {

    private LoginPage loginPage;

    public Login_Steps() {
        super(null);
    }

    @When("the user enters a valid username")
    public void the_user_enters_a_valid_username() {

        launchBrowser("chrome");
        openUrl("https://adactinhotelapp.com/");
        // Initialize POM after browser launch
        loginPage = new LoginPage(driver);
        loginPage.getUsername().sendKeys("masif1118");
    }

    @When("the user enters a valid password")
    public void the_user_enters_a_valid_password() {
        loginPage.getPassword().sendKeys("EMBMEO");
    }

    @When("the user clicks the Login button")
    public void the_user_clicks_the_login_button() {
        loginPage.getLogin().click();
    }

    @Then("the user should be successfully logged in")
    public void the_user_should_be_successfully_logged_in() {

        WebElement dd_location =
                driver.findElement(By.id("location"));

        Select sd2 = new Select(dd_location);
        sd2.selectByIndex(2);

        closeBrowser();
    }
}
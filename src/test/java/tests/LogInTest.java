package tests;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LogInPage;
import pages.SignUpPage;

public class LogInTest extends TestBase {

    HomePage homeObject;
    LogInPage loginPage;

    @Test(priority =1)
    public void userCanLoginSuccessfully() {
        homeObject = new HomePage(driver);
        loginPage = new LogInPage(driver);
        driver.get("https://www.demoblaze.com/");

        String username = TEST_USERNAME + "login";
        String password = TEST_PASSWORD;
        homeObject.openSignUpPage();
        new SignUpPage(driver).userSignUp(username, password);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        String signUpAlert = wait.until(ExpectedConditions.alertIsPresent()).getText();
        Assert.assertEquals(signUpAlert, "Sign up successful.",
                "The login test must create its own user before testing login.");
        driver.switchTo().alert().accept();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("signInModal")));

        homeObject.openLogInPage();
        loginPage.userLogin(username, password);
        String loginResult = wait.until(currentDriver -> {
            try {
                Alert alert = currentDriver.switchTo().alert();
                String message = alert.getText();
                alert.accept();
                return "Login rejected: " + message;
            } catch (NoAlertPresentException e) {
                return currentDriver.manage().getCookieNamed("tokenp_") == null ? null : "success";
            }
        });
        Assert.assertEquals(loginResult, "success", loginResult);

        driver.navigate().refresh();
        WebDriverWait authenticatedWait = new WebDriverWait(driver, Duration.ofSeconds(30));
        authenticatedWait.until(ExpectedConditions.visibilityOf(homeObject.logoutLinkElement()));
        authenticatedWait.until(ExpectedConditions.visibilityOf(homeObject.welcomeLinkElement()));
        Assert.assertTrue(homeObject.isLogoutLinkDisplayed(), "Log out link should be visible after login.");
        Assert.assertTrue(homeObject.isWelcomeLinkDisplayed(), "Welcome link should be visible after login.");
    }

    @Test(priority = 2, dependsOnMethods = "userCanLoginSuccessfully")
    public void testSliderFunctionalityAfterLogin() {
        homeObject = new HomePage(driver);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement slider = driver.findElement(By.id("carouselExampleIndicators"));
        Assert.assertTrue(slider.isDisplayed());
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("logInModal")));
        homeObject.clickNextSlider();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(
                "#carouselExampleIndicators a[data-slide='prev']")));
        homeObject.clickPreviousSlider();
        Assert.assertTrue(slider.isDisplayed());
    }
}
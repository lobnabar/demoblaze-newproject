package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

public class SearchByCategoriesTest extends TestBase {

    private void verifyCategory(String categoryName, List<String> expectedKeywords) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        List<String> oldTitles = wait.until(currentDriver -> {
            List<WebElement> cards = currentDriver.findElements(By.className("card-title"));
            if (cards.isEmpty()) {
                return null;
            }
            try {
                return cards.stream()
                        .map(WebElement::getText)
                        .map(String::toLowerCase)
                        .toList();
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });

        driver.findElement(By.linkText(categoryName)).click();

        List<String> categoryTitles = wait.until(driver -> {
            List<WebElement> cards = driver.findElements(By.className("card-title"));
            if (cards.isEmpty()) {
                return null;
            }

            try {
                List<String> titles = new java.util.ArrayList<>();
                for (WebElement card : cards) {
                    titles.add(card.getText().toLowerCase());
                }
                boolean categoryLoaded = !titles.equals(oldTitles)
                        && titles.stream().allMatch(title -> expectedKeywords.stream()
                                .anyMatch(keyword -> title.contains(keyword.toLowerCase())));
                return categoryLoaded ? titles : null;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });

        for (String title : categoryTitles) {
            boolean isMatch = expectedKeywords.stream()
                    .anyMatch(keyword -> title.contains(keyword.toLowerCase()));

            Assert.assertTrue(isMatch,
                    "Found product '" + title + "' which does not belong in " + categoryName);
        }
    }

    @Test
    public void testPhones() {
        verifyCategory("Phones", Arrays.asList("Samsung", "Nokia", "iPhone", "HTC", "Sony", "Nexus 6"));
    }

    @Test
    public void testLaptops() {
        verifyCategory("Laptops", Arrays.asList("Sony", "Dell", "MacBook", "ASUS", "HP"));
    }

    @Test
    public void testMonitors() {
        verifyCategory("Monitors", Arrays.asList("Apple", "ASUS", "Dell"));
    }
}
package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

public class SearchByCategoriesTest extends TestBase {

    private void verifyCategory(String categoryName, List<String> expectedKeywords) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        List<String> oldTitles = driver.findElements(By.className("card-title"))
                .stream()
                .map(WebElement::getText)
                .map(String::toLowerCase)
                .toList();

        driver.findElement(By.linkText(categoryName)).click();

        wait.until(driver -> {
            List<WebElement> cards = driver.findElements(By.className("card-title"));
            if (cards.isEmpty()) {
                return false;
            }

            Set<String> newTitles = new LinkedHashSet<>();
            for (WebElement card : cards) {
                newTitles.add(card.getText().toLowerCase());
            }
            return !newTitles.equals(new LinkedHashSet<>(oldTitles));
        });

        List<WebElement> products = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(By.className("card-title")));

        for (WebElement product : products) {
            String title = product.getText().toLowerCase();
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
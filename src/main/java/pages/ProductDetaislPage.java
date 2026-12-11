package pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProductDetaislPage extends PageBase {

	public ProductDetaislPage(WebDriver driver) {
		super(driver);
		
	}
	@FindBy(xpath="//a[text()='Add to cart']")
	WebElement addToCartBtn;
	public void AddToCart()
    {
		new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.elementToBeClickable(addToCartBtn)).click();
    }
	public void acceptProductAddedAlert() {
		// TODO Auto-generated method stub
		
	}
}

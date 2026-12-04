package com.example.automation.core.controls;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.Select;

public class Selection {
	private final RemoteWebDriver driver;

	public Selection(RemoteWebDriver driver) {
		this.driver = driver;
	}

	public Selection(AppiumDriver driver) {
		this.driver = driver;
	}
	/***
	 * Select the normal dropdown control by visible text
	 * @param element : WebElement
	 * @param label : value that need to select
	 */
	public void selectOptionByLabel(WebElement element, String label) {
		Select select = new Select(element);
		select.selectByVisibleText(label);
	}

	/***
	 * Select normally dropdown control by index
	 * @param element : WebElement
	 * @param index : value that need to select
	 */
	public void selectOptionByIndex(WebElement element, int index) {
		Select select = new Select(element);
		select.selectByIndex(index - 1);
	}

	/**
	 * Select special dropdown control by visiable Text. The special dropdown control has a format: ul/li/a/span
	 *
	 * @param element : WebElement:
	 * @param text : value
	 */
	public void selectSpecControlByVisibleText(WebElement element, String text) {
		element.click();
		WebElement optElement = element.findElement(By.xpath("./following-sibling::ul/descendant::span[text()='" + text + "']"));
		optElement.click();
	}


	/**
	 * Select special dropdown control by visible text used by some sites. The special dropdown control has a format: ul/li/a
	 * @param element
	 * @param text
	 */
	public void selectItemByVisible(WebElement element, String text) {
		element.click();
		WebElement optElement = element.findElement(By.xpath("./following-sibling::ul/descendant::a[text()='" + text + "']"));
		optElement.click();
	}
	/**
	 * Select special dropdown control by visible text used by some sites. The special dropdown control has a format: ul/li/a
	 * @param element
	 * @param text
	 */
	public void selectItemByVisibleByJavaScript(WebElement element, String text) {
		WebElement optElement = element.findElement(By.xpath("./following-sibling::ul/descendant::a[text()='" + text + "']"));
		clickWithJavascript(optElement);
	}

	public void clickWithJavascript(WebElement webElement) {
		driver.executeScript("arguments[0].click();", webElement);
	}
}

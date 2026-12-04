package com.example.automation.core.controls;

import com.example.automation.core.helper.Constants;
import com.example.automation.core.page.NativeBasePage;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import org.testng.Assert;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public abstract class MobileTableBase extends NativeBasePage {
	
	protected WebElement table;
	private String iOSTableCell = ".//XCUIElementTypeCell";
	private String androidTableCell = ".//android.view.ViewGroup";
	
	protected MobileTableBase(AppiumDriver driver, WebElement table) {
		super();
		this.table = table;
		this.driver = driver;
		contextSwitching = (SupportsContextSwitching) driver;
		interactsWithApps = (InteractsWithApps) driver;
	}
	protected MobileTableBase(WebElement table) {
		super();
		this.table = table;
	}
	
	// get list of column name on table
	public List<WebElement> getColumnNames() {
		List<WebElement> columnNames;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			columnNames = table.findElements(By.xpath(iOSTableCell));
		} else {
			columnNames = table.findElements(By.xpath(androidTableCell));
		}
		return columnNames;
	}
	
	//get index of column based on column name
	public int getColumnIndex(String columnName) {
		for (int i = 0; i < getColumnNames().size(); i++) {
			if (columnName.equalsIgnoreCase(getColumnNames().get(i).getText().trim())) {
				return i + 1;
			}
		}
		return -1;
	}
	
	//get column header name base on index
	public String getColumnHeaderName(int index) {
		return getColumnNames().get(index - 1).getText();
	}
	
	//get all column name
	public List<String> getColumnHeaderNames() {
		return Collections.emptyList();
	}
	
	//get WebElement column header by name
	public WebElement getColumnHeaderByName(String columnName) {
		int columnIndex = getColumnIndex(columnName);
		return getColumnNames().get(columnIndex - 1);
	}
	
	// Is the column name exist in the table
	public boolean isColumnNameExist(String columnName) {
		return getColumnIndex(columnName) > 0;
	}
	
	// Get the value based on the row, col index (1-based index)
	public String getCellValue(int colIndex, int rowIndex) {
		return getCell(colIndex, rowIndex).getText();
	}
	
	// Get web element at the cell
	public WebElement getCell(int colIndex, int rowIndex) {
		List<WebElement> rows = getRows();
		WebElement cell;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			cell = rows.get(rowIndex - 1)
					.findElements(By.xpath(iOSTableCell))
					.get(colIndex - 1);
		} else {
			cell = rows.get(rowIndex - 1)
					.findElements(By.xpath(androidTableCell))
					.get(colIndex - 1);
		}
		return cell;
	}
	
	public WebElement getCell(String colName, int rowIndex) {
		int colIndex = getColumnIndex(colName);
		return getCell(colIndex, rowIndex);
	}
	
	// Get the value based on the row (1-based index), col name
	public String getCellValueByColumnName(String columnName, int rowIndex) {
		List<WebElement> rows = getRows();
		int colIndex = getColumnIndex(columnName);
		String cellValue;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			cellValue = rows.get(rowIndex - 1)
					.findElements(By.xpath(iOSTableCell))
					.get(colIndex - 1)
					.getText().trim();
		} else {
			cellValue = rows.get(rowIndex - 1)
					.findElements(By.xpath(androidTableCell))
					.get(colIndex - 1)
					.getText().trim();
		}
		return cellValue;
	}
	
	// Validate the cell value on the row, col name (1-based index)
	public void verifyCellValueByColumnName(String columnName, int rowIndex, String expectedValue) {
		List<WebElement> rows = getRows();
		int colIndex = getColumnIndex(columnName);
		String actualValue;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			actualValue = rows.get(rowIndex - 1)
					.findElements(By.xpath(iOSTableCell))
					.get(colIndex - 1)
					.getText();
		} else {
			actualValue = rows.get(rowIndex - 1)
					.findElements(By.xpath(androidTableCell))
					.get(colIndex - 1)
					.getText();
		}
		Assert.assertEquals(actualValue, expectedValue);
	}
	
	// Find row index by cell value
	public int findRowIndexByCellValue(String columnName, String cellValue) {
		List<WebElement> rows = getRows();
		int colIndex = getColumnIndex(columnName);
		for (int i = 0; i < rows.size(); i++) {
			String currentValue = getCellValue(colIndex, i + 1).trim();
			if (currentValue.equals(cellValue)) {
				return i + 1;
			}
		}
		return -1;
	}
	
	// Get number of rows
	public int getNumberOfRows() {
		int numberOfRows;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			numberOfRows = table.findElements(By.xpath(iOSTableCell)).size();
		} else {
			numberOfRows = table.findElements(By.xpath(androidTableCell)).size();
		}
		return numberOfRows;
	}
	
	// Get number of columns
	public int getNumberOfCols() {
		return getColumnNames().size();
	}
	
	// Get row by WebElement
	public WebElement getRow(int rowIndex) {
		WebElement row;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			row = table.findElements(By.xpath(iOSTableCell)).get(rowIndex - 1);
		} else {
			row = table.findElements(By.xpath(androidTableCell)).get(rowIndex - 1);
		}
		return row;
	}
	
	// Get list of row by WebElement
	public List<WebElement> getRows() {
		List<WebElement> rows;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			rows = table.findElements(By.xpath(iOSTableCell));
		} else {
			rows = table.findElements(By.xpath(androidTableCell));
		}
		return rows;
	}
	
	
	// Click on row by index
	public void clickOnRowByIndex(int index) {
		List<WebElement> rows = getRows();
		rows.get(index).click();
	}
	
	// Get row by value
	public WebElement getRowByValue(String value) {
		WebElement row;
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			row = table.findElement(By.xpath(".//XCUIElementTypeCell[contains(@name,'" + value.trim() + "')]"));
		} else {
			row = table.findElement(By.xpath(".//android.view.ViewGroup[contains(@content-desc,'" + value.trim() + "')]"));
		}
		return row;
	}
	
	// Click on row by
	public void clickOnRowByValue(String value) {
		this.getRowByValue(value).click();
	}
	
	//Get Text of Last Element
	public String getTextOfLastItemInList(List<WebElement> listElements) {
		return listElements.get(listElements.size() - 1).getText();
	}
	
	//Scroll To An Element
	public void scrollToElementByNameIOS(String name) {
		boolean stopScrolling = false;
		String comparedLastItemName = null;
		JavascriptExecutor js = driver;
		HashMap<String, String> scrollObject = new HashMap<>();
		
		while (!stopScrolling) {
			List<WebElement> listElements = getRows();
			String lastItemName = getTextOfLastItemInList(listElements);
			try {
				//Break if element present
				getRowByValue(name).isDisplayed();
				break;
			} catch (NoSuchElementException e) {
				//Scroll if element not present
				if (lastItemName.equals(comparedLastItemName)) {
					//Stop scrolling when scrolled to the end of list
					stopScrolling = true;
					logger.fail("Stop scrolling, cannot find element '" + name + "'!");
				} else {
					WebElement parentScrollView = table;
					scrollObject.put("element", ((RemoteWebElement)parentScrollView).getId());
					scrollObject.put("direction", "down");
					js.executeScript("mobile:scroll", scrollObject);
					comparedLastItemName = lastItemName;
				}
			}
		}
	}
	
	public List<WebElement> scrollToElementByNameAndroid(String name) {
		String tableID = table.getAttribute("resourceId");
		String scrollableElement = "new UiScrollable(new UiSelector().resourceId(\"" + tableID + "\"))";
		String childElement = "new UiSelector().textContains(\"" + name.trim() + "\"";
		return driver.findElements(AppiumBy.androidUIAutomator((scrollableElement + ".scrollIntoView(" + childElement + "));")));
		
	}
	
	public void scrollToElementByName(String name) {
		if (platformName.equalsIgnoreCase(Constants.IOS)) {
			scrollToElementByNameIOS(name);
		} else {
			scrollToElementByNameAndroid(name);
		}
	}
	
}

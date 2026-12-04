package com.example.automation.core.controls;

import com.example.automation.core.page.BasePage;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;

import java.util.Collections;
import java.util.List;

public abstract class TableBase extends BasePage {
	protected WebElement table;
	private List<WebElement> columnNames;

	//Table base constructor
	protected TableBase(WebElement table, RemoteWebDriver webDriver) {
		this.table = table;
		driver = webDriver;
	}

	// get list of column name on table
	public List<WebElement> getColumns() {
		return table.findElements(By.xpath(".//thead//th"));
	}

	//get index of column based on column name
	public int getColumnIndex(String columnName) {
		for (int i = 0; i < getColumns().size(); i++) {
			if (columnName.equalsIgnoreCase(getColumns().get(i).getText().trim())) {
				return i + 1;
			}
		}
		return -1;
	}

	//get column header name base on index
	public String getColumnHeaderName(int index) {
		return getColumns().get(index - 1).getText();
	}

	//get all column name
	public List<String> getColumnHeaderNames() {
		return Collections.emptyList();
	}

	//get WebElement column header by name
	public WebElement getColumnHeaderByName(String columnName) {
		int columnIndex = getColumnIndex(columnName);
		return getColumns().get(columnIndex - 1);
	}

	// Is the column name exist in the table
	public boolean isColumnNameExist(String columnName) {
		return getColumnIndex(columnName) > 0;
	}

	// Get the value based on the row, col index (1-based index)
	public String getCellValue(int colIndex, int rowIndex) {
		return getCell(colIndex, rowIndex)
				.getText();
	}

	// Get web element at the cell
	public WebElement getCell(int colIndex, int rowIndex) {
		List<WebElement> rows = this.getRows();
		return rows.get(rowIndex - 1)
				.findElements(By.cssSelector("td"))
				.get(colIndex - 1);
	}

	public WebElement getCell(String colName, int rowIndex) {
		int colIndex = getColumnIndex(colName);
		return getCell(colIndex, rowIndex);
	}
	// Get the value based on the row (1-based index), col name
	public String getCellValueByColumnName(String columnName, int rowIndex) {
		List<WebElement> rows = this.getRows();
		int colIndex = getColumnIndex(columnName);
		return rows.get(rowIndex - 1)
				.findElements(By.cssSelector("td"))
				.get(colIndex - 1)
				.getText().trim();
	}

	// Validate the cell value on the row, col name (1-based index)
	public void verifyCellValueByColumnName(String columnName, int rowIndex, String expectedValue) {
		List<WebElement> rows = this.getRows();
		int colIndex = getColumnIndex(columnName);
		String actualValue = rows.get(rowIndex - 1)
				.findElements(By.cssSelector("td"))
				.get(colIndex - 1)
				.getText();
		Assert.assertEquals(actualValue, expectedValue);
	}

	// Find row index by cell value
	public int findRowIndexByCellValue(String columnName, String cellValue) {
		List<WebElement> rows = this.getRows();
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
		return this.getRows().size();
	}

	// Get number of columns
	public int getNumberOfCols() {
		return columnNames.size();
	}

	// Get row by WebElement
	public WebElement getRow(int rowIndex) {
		return this.getRows().get(rowIndex - 1);
	}

	// Get list of row by WebElement
	public List<WebElement> getRows() {
		return table.findElements(By.cssSelector("tr[jsonData-row-id]"));
	}


	// Scroll to last row of table
	public void scrollToLastRow() {
		List<WebElement> rows = getRows();
		int numberOfRows = rows.size();
		boolean isScroll = true;
		while (isScroll) {
			WebElement lastRow = rows.get(numberOfRows - 1);
			driver.executeScript("arguments[0].scrollIntoView(true);", lastRow);
			rows = getRows();
			if (rows.size() == numberOfRows) {
				isScroll = false;
			} else {
				numberOfRows = rows.size();
			}
		}
	}

	// Click on row by index
	public void clickOnRowByIndex(int index) {
		this.getRow(index).click();
	}

	// Get row by value
	public WebElement getRowByValue(String value) {
		return table.findElement(By.xpath(".//div[contains(text(),'" + value.trim() + "')]"));
	}

	// Click on row by
	public void clickOnRowByValue(String value) {
		this.getRowByValue(value).click();
	}

}
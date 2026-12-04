package com.example.automation.core.helper;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.testng.Assert;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelCreationHelper {

    //region Convert HTML to Excel

    /**
     * Checks if the input is a valid URL.
     *
     * @param input the input to check
     * @return true if the input is a valid URL, false otherwise
     */
    private boolean isValidURL(String input) {
        try {
            new URL(input);
            return true;
        } catch (MalformedURLException e) {
            return false;
        }
    }

    /**
     * Parses the HTML document from the given path.
     *
     * @param htmlPath the path to the HTML file
     * @return the parsed Document object
     * @throws IOException if an I/O error occurs
     */
    private Document parseHtmlDocument(String htmlPath) throws IOException {
        return isValidURL(htmlPath) ? Jsoup.parse(new URL(htmlPath), 3000) : Jsoup.parse(new File(htmlPath), "UTF-8");
    }

    /**
     * Parses a table row and returns the data as a list of XSSFRichTextString objects.
     *
     * @param row   the table row element
     * @param fonts the map of fonts
     * @return the parsed row data
     */
    private List<XSSFRichTextString> parseTableRow(Element row, Map<String, XSSFFont> fonts) {
        List<XSSFRichTextString> rowData = new ArrayList<>();
        for (Element col : row.select("th, td")) {
            rowData.add(parseTableCell(col, fonts));
        }
        return rowData;
    }

    /**
     * Parses a table cell and returns the data as an XSSFRichTextString object.
     *
     * @param col   the table cell element
     * @param fonts the map of fonts
     * @return the parsed cell data
     */
    private XSSFRichTextString parseTableCell(Element col, Map<String, XSSFFont> fonts) {
        XSSFRichTextString richText = new XSSFRichTextString();
        Elements spans = col.select("span");

        if (spans.isEmpty()) {
            richText.append(col.text(), fonts.get(FontStyle.BLACK.getName()));
        } else {
            for (Element span : spans) {
                String text = span.text();
                XSSFFont font = fonts.get(FontStyle.BLACK.getName()); // default font
                if (span.hasClass("diff-removed")) {
                    font = fonts.get(FontStyle.RED.getName());
                } else if (span.hasClass("diff-added")) {
                    font = fonts.get(FontStyle.GREEN.getName());
                } else if (span.hasClass("diff-normal")) {
                    font = fonts.get(FontStyle.GRAY.getName());
                }
                richText.append(text, font);
            }
        }
        return richText;
    }

    /**
     * Extracts table data from an HTML file and returns it as a list of lists of XSSFRichTextString objects.
     *
     * @param htmlPath the path to the HTML file
     * @return the table data from the HTML file
     */
    public List<List<XSSFRichTextString>> getExcelDataFromHtmlFile(String htmlPath) {
        List<List<XSSFRichTextString>> tableData = new ArrayList<>();

        try {
            Document doc = parseHtmlDocument(htmlPath);
            Element table = doc.selectFirst("table");
            if (table == null) return tableData;

            XSSFWorkbook tempWorkbook = new XSSFWorkbook();
            Map<String, XSSFFont> fonts = createFonts(tempWorkbook);

            for (Element row : table.select("tr")) {
                tableData.add(parseTableRow(row, fonts));
            }

            tempWorkbook.close();
        } catch (IOException e) {
            Assert.fail("IOException occurred while reading the HTML file: " + e.getMessage());
        }

        return tableData;
    }

    //endregion

    /**
     * Creates a font with the specified color and strikethrough style.
     *
     * @param workbook      the XSSFWorkbook object
     * @param color         the color of the font
     * @param strikethrough true if the font has a strikethrough style, false otherwise
     * @return the created XSSFFont object
     */
    private XSSFFont createFont(XSSFWorkbook workbook, Color color, boolean strikethrough) {
        XSSFFont font = workbook.createFont();
        font.setColor(new XSSFColor(color, new DefaultIndexedColorMap()));
        font.setStrikeout(strikethrough);
        return font;
    }

    /**
     * Creates a map of fonts for different span styles.
     *
     * @param workbook the XSSFWorkbook object
     * @return a map of fonts
     */
    private Map<String, XSSFFont> createFonts(XSSFWorkbook workbook) {
        Map<String, XSSFFont> fonts = new HashMap<>();
        for (FontStyle style : FontStyle.values()) {
            fonts.put(style.getName(), createFont(workbook, style.getColor(), style.isStrikethrough()));
        }
        return fonts;
    }

    /**
     * Sets the auto-filter on the header row for each sheet in the workbook.
     *
     * @param workbook   the XSSFWorkbook object representing the Excel workbook
     * @param sheetsData a map containing sheet names as keys and their corresponding data as values
     */
    public void setAutoFilterOnHeaderRow(XSSFWorkbook workbook, Map<String, List<List<XSSFRichTextString>>> sheetsData) {
        for (Map.Entry<String, List<List<XSSFRichTextString>>> entry : sheetsData.entrySet()) {
            String sheetName = entry.getKey();
            List<List<XSSFRichTextString>> tableData = entry.getValue();

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                sheet = workbook.createSheet(sheetName);
            }
            if (!tableData.isEmpty()) {
                sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, tableData.get(0).size() - 1));
            }
        }
    }

    /**
     * Formats the cells in the Excel workbook to wrap text.
     *
     * @param workbook   the XSSFWorkbook object representing the Excel workbook
     * @param sheetsData a map containing sheet names as keys and their corresponding data as values
     */
    public void formatWrapStyle(XSSFWorkbook workbook, Map<String, List<List<XSSFRichTextString>>> sheetsData) {
        for (Map.Entry<String, List<List<XSSFRichTextString>>> entry : sheetsData.entrySet()) {
            String sheetName = entry.getKey();
            List<List<XSSFRichTextString>> tableData = entry.getValue();

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                sheet = workbook.createSheet(sheetName);
            }
            CellStyle wrapStyle = workbook.createCellStyle();
            wrapStyle.setWrapText(true);

            for (int rowIndex = 0; rowIndex < tableData.size(); rowIndex++) {
                Row excelRow = sheet.createRow(rowIndex);
                List<XSSFRichTextString> rowData = tableData.get(rowIndex);

                for (int colIndex = 0; colIndex < rowData.size(); colIndex++) {
                    Cell cell = excelRow.createCell(colIndex);
                    cell.setCellValue(rowData.get(colIndex));
                    cell.setCellStyle(wrapStyle);
                }
            }
        }
    }

    /**
     * Sets the column width for each sheet in the workbook.
     *
     * @param workbook     the XSSFWorkbook object representing the Excel workbook
     * @param sheetsData   a map containing sheet names as keys and their corresponding data as values
     * @param columnWidths a list of column widths
     */
    public void setColumnWidth(XSSFWorkbook workbook, Map<String, List<List<XSSFRichTextString>>> sheetsData, List<Integer> columnWidths) {
        for (String sheetName : sheetsData.keySet()) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                sheet = workbook.createSheet(sheetName);
            }
            for (int columnIndex = 0; columnIndex < columnWidths.size(); columnIndex++) {
                int width = columnWidths.get(columnIndex);
                if (width != -1) {
                    sheet.setColumnWidth(columnIndex, width * 256);
                }
            }
        }
    }

    /**
     * Saves the Excel workbook to the specified path.
     *
     * @param workbook  the XSSFWorkbook object representing the Excel workbook
     * @param excelPath the path to save the Excel file
     */
    public void saveDataToExcel(XSSFWorkbook workbook, String excelPath) {
        try (FileOutputStream fileOut = new FileOutputStream(excelPath)) {
            workbook.write(fileOut);
        } catch (IOException e) {
            Assert.fail("IOException occurred while saving the Excel file: " + e.getMessage());
        }
    }

    /**
     * Adds a new column to the table data with the specified header and value.
     *
     * @param tableData the table data to add the column to
     * @param header    the header of the new column
     * @param value     the value of the new column
     */
    public void addNewColumnWithSameValue(List<List<XSSFRichTextString>> tableData, String header, String value) {

        tableData.get(0).add(new XSSFRichTextString(header));
        for (List<XSSFRichTextString> row : tableData.subList(1, tableData.size())) {
            row.add(new XSSFRichTextString(value));
        }
    }

    public enum FontStyle {
        RED("red", new Color(255, 0, 0), true),
        GREEN("green", new Color(0, 128, 0), false),
        BLACK("black", new Color(0, 0, 0), false),
        GRAY("gray", new Color(128, 128, 128), false);

        private final String name;
        private final Color color;
        private final boolean strikethrough;

        FontStyle(String name, Color color, boolean strikethrough) {
            this.name = name;
            this.color = color;
            this.strikethrough = strikethrough;
        }

        public String getName() {
            return name;
        }

        public Color getColor() {
            return color;
        }

        public boolean isStrikethrough() {
            return strikethrough;
        }
    }
}

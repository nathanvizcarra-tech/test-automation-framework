package com.example.automation.core.helper;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ImagePdf {
    private String fileName;
    private String header;
    private int scalePercent = 16;
    private static final String BASELINE = "Baseline";
    private static final String MSG = "ImagePdf file: {0} is created successfully";
    private static final String NOT_FOUND = "Not found";


    private static final Logger LOGGER = Logger.getLogger(ImagePdf.class.getName());

    public ImagePdf(String fileName) {
        setHeader(fileName);
    }

    public ImagePdf(String fileName, int scalePercent) {
        this.setHeader(fileName);
        this.setScalePercent(scalePercent);
    }

    private String getFileName() {
        return fileName;
    }

    private void setFileName(String fileName) {
        this.fileName = fileName;
    }

    private void setHeader(String fileName) {
        this.setFileName(fileName);
        String[] fileNameParts = this.getFileName().split("_");
        this.header = fileNameParts[0];
    }

    private String getHeader() {
        return header;
    }

    private int getScalePercent() {
        return scalePercent;
    }

    private void setScalePercent(int scalePercent) {
        this.scalePercent = scalePercent;
    }

    private void addTableHeader(PdfPTable table) {
        Stream.of(BASELINE, this.getHeader())
                .forEach(columnTitle -> {
                    PdfPCell pdfHeader = new PdfPCell();
                    pdfHeader.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    pdfHeader.setBorderWidth(2);
                    pdfHeader.setPhrase(new Phrase(columnTitle));
                    pdfHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(pdfHeader);
                });
    }

    private void addTableHeader(PdfPTable table, String... headers) {
        for (String headerStr : headers) {
            PdfPCell pdfHeader = new PdfPCell();
            pdfHeader.setBackgroundColor(BaseColor.LIGHT_GRAY);
            pdfHeader.setBorderWidth(2);
            pdfHeader.setPhrase(new Phrase(headerStr));
            pdfHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(pdfHeader);
        }
    }

    private void addImageCellIntoTable(PdfPTable table, String imagePath) throws IOException, BadElementException {
        Image image = Image.getInstance(imagePath);
        image.scalePercent(this.getScalePercent());
        PdfPCell imageCell = new PdfPCell(image);
        imageCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        imageCell.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(imageCell);
    }

    public boolean createPdfFileTwoFolders(String baselinePath, String comparePath) throws IOException, DocumentException {
        List<String> baselinePaths = this.getAllFilePathsInDirectory(baselinePath);
        List<String> comparePaths = this.getAllFilePathsInDirectory(comparePath);

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(fileName));
        document.open();
        document.add(this.createTableFromTwoFolders(baselinePaths, comparePaths));
        document.close();
        if (baselinePaths.size() != comparePaths.size()) {
            LOGGER.log(Level.INFO, "Number of screenshot files in 2 folders are not equal!!!\r\n Baseline folder: {} \r\n Compare folder: {}",
                    new Object[]{comparePaths.size(), baselinePaths.size()});

            return false;
        } else {
            LOGGER.log(Level.INFO, MSG, fileName);
            return true;
        }
    }

    public void createPdfFileThreeFolders(String baselinePath, String comparePath, String resultPath) throws IOException, DocumentException {
        List<String> baselinePaths = this.getAllFilePathsInDirectory(baselinePath);
        List<String> comparePaths = this.getAllFilePathsInDirectory(comparePath);
        List<String> resultPaths = this.getAllFilePathsInDirectory(resultPath);

        Collections.sort(baselinePaths);
        Collections.sort(comparePaths);
        Collections.sort(resultPaths);

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(fileName));
        document.open();
        document.add(this.createTableFromFolders(baselinePaths, comparePaths, resultPaths));
        document.close();
        if (baselinePaths.size() != comparePaths.size() || baselinePaths.size() != resultPaths.size()) {
            LOGGER.log(Level.INFO, "Number of screenshot files in 2 folders are not equal!!!\r\n Baseline folder: {} \r\n Compare folder: {}",
                    new Object[]{comparePaths.size(), baselinePaths.size()});

        } else {
            LOGGER.log(Level.INFO, MSG, fileName);
        }
    }

    public void createPdfFormFolder(String dir) throws IOException, DocumentException {
        List<String> imgPaths = this.getAllFilePathsInDirectory(dir);

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(fileName));
        document.open();
        document.add(this.createTableFromFolder(imgPaths));
        document.close();
        LOGGER.log(Level.INFO, MSG, fileName);
    }

    private List<String> getAllFilePathsInDirectory(String relativePath) {
        List<String> result = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(Paths.get(relativePath))) {
            result = walk.map(Path::toString)
                    .filter(f -> f.endsWith(".png")).collect(Collectors.toList());

            result.sort(Comparator.naturalOrder());

        } catch (IOException e) {
            LogHelper.getInstance().fail(e.getMessage());
        }
        return result;
    }

    private PdfPTable createTableFromTwoFolders(List<String> listBaseLine, List<String> listCompare) throws IOException, DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        addTableHeader(table);
        int number = Math.max(listBaseLine.size(), listCompare.size());

        for (int i = 0; i < number; i++) {
            try {
                addImageCellIntoTable(table, listBaseLine.get(i));
            } catch (IndexOutOfBoundsException e) {
                addTextCellIntoTable(table, NOT_FOUND);
            }

            try {
                addImageCellIntoTable(table, listCompare.get(i));
            } catch (IndexOutOfBoundsException e) {
                addTextCellIntoTable(table, NOT_FOUND);
            }

        }
        return table;
    }

    @SafeVarargs
    private final PdfPTable createTableFromFolders(List<String>... listBaseLines) throws IOException, DocumentException {
        PdfPTable table = new PdfPTable(listBaseLines.length);
        table.setWidthPercentage(100);

        addTableHeader(table, "Production", "Staging", "Comparison Result");
        int number = 0;
        for (List<String> lst : listBaseLines) {
            number = Math.max(number, lst.size());
        }

        for (int i = 0; i < number; i++) {
            for (List<String> lst : listBaseLines) {
                try {
                    addImageCellIntoTable(table, lst.get(i));
                } catch (IndexOutOfBoundsException e) {
                    addTextCellIntoTable(table, NOT_FOUND);
                }
            }
        }
        return table;
    }

    private PdfPTable createTableFromFolder(List<String> imgPaths) throws IOException, DocumentException {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);

        addTableHeader(table);
        for (String imgPath : imgPaths) {
            try {
                addImageCellIntoTable(table, imgPath);
            } catch (IndexOutOfBoundsException e) {
                addTextCellIntoTable(table, NOT_FOUND);
            }
        }
        return table;
    }

    private void addTextCellIntoTable(PdfPTable table, String data) {
        table.addCell(new Phrase(data, new Font(Font.FontFamily.TIMES_ROMAN, 8,
                Font.NORMAL)));
    }
}

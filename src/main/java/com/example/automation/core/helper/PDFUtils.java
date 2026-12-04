package com.example.automation.core.helper;

import com.itextpdf.testutils.CompareTool;
import com.itextpdf.text.DocumentException;

import java.io.IOException;

public class PDFUtils {

    private static final LogHelper logger = LogHelper.getInstance();

    private static final CompareTool compareTool = new CompareTool();


    private PDFUtils() {
        //Do nothing
    }

    public static String compare(String outPdf, String cmpPdf) {
        String result = "Fail";
        try {
            result = compareTool.compareByContent(outPdf, cmpPdf, "", "Diff");
        } catch (DocumentException | IOException e1) {
            logger.fail(e1.getMessage());
        } catch (InterruptedException e2) {
            logger.info(e2.getMessage());
            Thread.currentThread().interrupt();
        }
        return result;
    }

    public static boolean compareBoolean(String outPdf, String cmpPdf) {
        return null == compare(outPdf, cmpPdf);
    }
}

package com.example.automation.core.helper;

import com.itextpdf.text.DocumentException;
import com.example.automation.core.aws.AWSS3UploadFile;
import com.example.automation.core.common.CommonActions;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileUtils {

    private static final LogHelper logger = LogHelper.getInstance();
    private static final String RESOURCE_TEST_PATH = "src/test/resources";

    private FileUtils() {
        // Do nothing
    }

    public static String convertRelativePathIntoAbsPath(String relativePath) {
        Path path = Paths.get(relativePath);
        logger.info("Absolute Path: " + path.toAbsolutePath());
        return String.valueOf(path.toAbsolutePath());
    }

    public static void createPdfFile(String fileName, String dir) {
        ImagePdf imagePdf = new ImagePdf(fileName);
        try {
            imagePdf.createPdfFormFolder(dir);
        } catch (IOException | DocumentException e) {
            logger.fail(e.getMessage());
        }
    }

    public static void createPdfFile(String fileName, String dir, int scalePercent) {
        ImagePdf imagePdf = new ImagePdf(fileName, scalePercent);
        try {
            imagePdf.createPdfFormFolder(dir);
        } catch (IOException | DocumentException e) {
            logger.fail(e.getMessage());
        }
    }

    /**
     * Create pdf file containing screenshot from 2 folders. The number of screenshot files in both folder must be equal
     *
     * @param fileName
     * @param baselinePath
     * @param comparePath
     */

    public static void createPdfFromTwoFolders(String fileName, String baselinePath, String comparePath) {
        ImagePdf imagePdf = new ImagePdf(fileName);
        try {
            imagePdf.createPdfFileTwoFolders(baselinePath, comparePath);
        } catch (IOException | DocumentException e) {
            logger.fail(e.getMessage());
        }
    }

    public static void createPdfFromTwoFolders(String fileName, String baselinePath, String comparePath, int scalePercent) {
        ImagePdf imagePdf = new ImagePdf(fileName, scalePercent);
        try {
            imagePdf.createPdfFileTwoFolders(baselinePath, comparePath);
        } catch (IOException | DocumentException e) {
            logger.fail(e.getMessage());
        }
    }

    public static void createPdfFromThreeFolders(String fileName, String baselinePath, String comparePath, String resultPath, int scalePercent) {
        ImagePdf imagePdf = new ImagePdf(fileName, scalePercent);
        try {
            imagePdf.createPdfFileThreeFolders(baselinePath, comparePath, resultPath);
        } catch (IOException | DocumentException e) {
            logger.fail(e.getMessage());
        }
    }

    public static void cleanDirectory(String directoryPath) {
        Path path = Paths.get(directoryPath);
        if (Files.exists(path)) {
            try {
                org.apache.commons.io.FileUtils.deleteDirectory(new File(directoryPath));
            } catch (IOException e) {
                logger.fail(e.getMessage());
            }
        } else {
            try {
                Files.createDirectories(path);
                org.apache.commons.io.FileUtils.deleteDirectory(new File(directoryPath));
            } catch (IOException e) {
                //fail to create directory
                logger.fail(e.getMessage());
            }
        }
    }

    public static String generateFileName(String fileExtension) {
        return DateTimeHelper.getTimeStamp()
                .replace("/", "")
                .replace(":", "")
                .trim() + fileExtension;
    }

    public static void createPdfFileTwoFolders(String fileName) {
        if (!Constants.getInstance().getComparisonLanguage().equals(Constants.BASELINE_COMPARISON_LANGUAGE)) {
            createPdfFromTwoFolders(fileName, Constants.BASELINE_DIR, Constants.COMPARE_DIR);
        }
    }

    public static void createPdfFileTwoFolders(String fileName, int scalePercent) {
        if (!Constants.getInstance().getComparisonLanguage().equals(Constants.BASELINE_COMPARISON_LANGUAGE)) {
            createPdfFromTwoFolders(fileName, Constants.BASELINE_DIR, Constants.COMPARE_DIR, scalePercent);
        }
    }

    public static void createPdfFileThreeFolders(String fileName, String baselinePath, String comparePath, String resultPath, int scalePercent) {
        createPdfFromThreeFolders(fileName, baselinePath, comparePath, resultPath, scalePercent);
    }

    public static void uploadFileS3(String pathS3Folder, String pathFile) {
        AWSS3UploadFile awss3UploadFile = new AWSS3UploadFile();
        awss3UploadFile.uploadFile(pathS3Folder, pathFile);
    }

    public static void uploadPdf(String pathS3Folder, String pathFile) {
        if (!Constants.getInstance().getComparisonLanguage().equals(Constants.BASELINE_COMPARISON_LANGUAGE)) {
            uploadFileS3(pathS3Folder, pathFile);
        }
    }

    public static <T> String getFileResource(Class<T> clazz, String filePath) {
        URL url = clazz.getClassLoader().getResource(filePath);
        assert url != null;
        Path dest = null;
        try {
            dest = Paths.get(url.toURI());
        } catch (URISyntaxException e) {
            throw CustomException.wrap(e);
        }
        assert dest != null;
        return dest.toAbsolutePath().toString();
    }

    /**
     * Removes any special characters not valid for file names in both Windows and macOS.
     *
     * @param input The input string from which to remove invalid characters.
     * @return A new string with all invalid characters removed.
     */
    public static String removeInvalidFileNameChars(String input) {
        // Define a regex pattern for invalid file name characters
        String invalidChars = "[\\\\/:*?\"<>|]";
        // Replace invalid characters with an empty string
        return input.replaceAll(invalidChars, "");
    }

    /**
     * Checks if a file exists at the specified path.
     *
     * @param path the path of the file to check
     * @return true if the file exists, false otherwise
     */
    public static boolean isFileExist(String path) {
        File file = new File(path);
        return file.exists();
    }

    public static JSONObject readJsonFile(String path) {
        JSONObject result = null;
        try (Reader reader = new FileReader(path)) {
            JSONParser parser = new JSONParser();
            result = (JSONObject) parser.parse(reader);
            if (result == null) {
                logger.fail("json file is null!!!");
            }
        } catch (IOException | ParseException e) {
            logger.fail(e.getMessage());
        }

        return result;
    }

    public static JSONArray readJsonFileAsJsonArray(String path) {
        JSONArray result = null;
        try (Reader reader = new FileReader(path)) {
            JSONParser parser = new JSONParser();
            result = (JSONArray) parser.parse(reader);
            if (result == null) {
                logger.fail("json file is null!!!");
            }
        } catch (IOException | ParseException e) {
            logger.fail(e.getMessage());
        }

        return result;
    }

    public static String getAbsolutePathTestResourceFile(String relativePath) {
        File file = new File(RESOURCE_TEST_PATH);
        String absolutePath = file.getAbsolutePath();
        return String.format("%s/%s", absolutePath, relativePath);
    }

    public static List<File> getAllFilesInDirectory(String dir) {
        List<File> files = new ArrayList<>();
        try (Stream<Path> pathStream = Files.walk(Paths.get(dir))) {
            files = pathStream.filter(Files::isRegularFile)
                    .map(Path::toFile)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return files;
    }

    public static void writeText(String fileName, String textToWrite, boolean isAppend) {
        int retryCount = 0;

        while (retryCount <= Constants.MAX_RETRY_COUNT) {
            try (FileOutputStream outputStream = new FileOutputStream(fileName, isAppend)) {
                byte[] strToBytes = textToWrite.getBytes();
                outputStream.write(strToBytes);
                break;
            } catch (IOException e) {
                logger.error("Error writing to the file: {}", e.getMessage());
                retryCount++;
                CommonActions.holdOn(Constants.TIMEOUT_1S);
            }
        }
    }

    public static void createDirectoryIfNotExist(String directoryPath) {
        Path path = Paths.get(directoryPath);
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
                logger.info("Directory created: {}", directoryPath);
            } catch (IOException e) {
                logger.fail(e.getMessage());
            }
        }
    }

    /**
     * Writes a formatted JSON string to a specified file.
     *
     * @param jsonString the JSON string to be written to the file
     * @param path       the path of the file where the JSON will be saved
     * @param overwrite  a boolean flag indicating whether to overwrite the file if it already exists
     */
    private static void writeJsonToFile(String jsonString, String path, boolean overwrite) {
        File file = new File(path);

        // Ensure parent directories exist
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs(); // Create missing directories
        }

        try (FileWriter fileWriter = new FileWriter(path, !overwrite)) {
            // Format the JSON string to make it more readable (pretty print)
            String prettyJsonString = formatJson(jsonString);

            // Write the formatted JSON string to the file
            fileWriter.write(prettyJsonString);

            // Log a message indicating successful file writing
            logger.info("Successfully wrote to the file: " + path);
        } catch (IOException e) {
            // Log an error message if an IOException occurs
            logger.fail(e.getMessage());
        }
    }

    /**
     * Writes a formatted JSON object to a specified file.
     *
     * @param jsonObject the JSONObject to be written to the file
     * @param path       the path of the file where the JSON will be saved
     * @param overwrite  a boolean flag indicating whether to overwrite the file if it already exists
     */
    public static void writeJsonToFile(JSONObject jsonObject, String path, boolean overwrite) {
        writeJsonToFile(jsonObject.toJSONString(), path, overwrite);
    }

    /**
     * Writes a formatted JSON array to a specified file.
     *
     * @param jsonArray the JSONArray to be written to the file
     * @param path      the path of the file where the JSON will be saved
     * @param overwrite a boolean flag indicating whether to overwrite the file if it already exists
     */
    public static void writeJsonToFile(JSONArray jsonArray, String path, boolean overwrite) {
        writeJsonToFile(jsonArray.toJSONString(), path, overwrite);
    }

    /**
     * Formats a JSON string to a pretty-printed format with indentation.
     * This method adds line breaks and indentation for readability.
     *
     * @param jsonString the JSON string to be formatted
     * @return a pretty-printed version of the JSON string
     */
    private static String formatJson(String jsonString) {
        StringBuilder formatted = new StringBuilder();
        int indent = 0; // Keeps track of the current indentation level
        boolean inQuotes = false; // Indicates whether the current character is within double quotes

        for (char c : jsonString.toCharArray()) {
            switch (c) {
                case '"': // Toggle inQuotes flag when encountering double quotes
                    inQuotes = !inQuotes;
                    formatted.append(c);
                    break;
                case '{':
                case '[':
                    formatted.append(c);
                    if (!inQuotes) {
                        formatted.append('\n');
                        indent++;
                        addIndentation(formatted, indent); // Add indentation for better visual structure
                    }
                    break;
                case '}':
                case ']':
                    if (!inQuotes) {
                        formatted.append('\n');
                        indent--;
                        addIndentation(formatted, indent); // Adjust indentation level before closing brace
                    }
                    formatted.append(c);
                    break;
                case ':':
                    formatted.append(c);
                    if (!inQuotes) {
                        formatted.append(" "); // Add a space after the colon when not in quotes
                    }
                    break;
                case ',':
                    formatted.append(c);
                    if (!inQuotes) {
                        formatted.append('\n');
                        addIndentation(formatted, indent); // Add indentation after each comma if not in quotes
                    }
                    break;
                default:
                    formatted.append(c); // Append other characters as is
            }
        }
        return formatted.toString(); // Return the formatted JSON string
    }

    /**
     * Adds the appropriate level of indentation to the given StringBuilder.
     *
     * @param sb     the StringBuilder to append indentation to
     * @param indent the number of spaces to use for indentation
     */
    private static void addIndentation(StringBuilder sb, int indent) {
        sb.append("    ".repeat(Math.max(0, indent))); // Add four spaces per level of indentation
    }

    /**
     * Combines a base path and a relative path to create a complete file path.
     *
     * @param basePath     The base path, representing the starting point for the file path.
     * @param relativePath The relative path to be appended to the base path.
     * @return A string representing the combined file path.
     */
    public static String combinePaths(String basePath, String relativePath) {
        Path combinedPath = Paths.get(basePath, relativePath);
        return combinedPath.toString();
    }

    /**
     * Deletes all files in the specified folder.
     *
     * @param folderPath The path of the folder.
     */
    public static void deleteFilesInFolder(String folderPath) {
        // Create a File object representing the folder
        File folder = new File(folderPath);

        // Check if the folder exists
        if (folder.exists() && folder.isDirectory()) {
            // Get an array of all files in the folder
            File[] files = folder.listFiles();

            // Delete each file
            if (files != null) {
                for (File file : files) {
                    Path path = Paths.get(file.getAbsolutePath());
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        logger.info("Failed to delete file {}: {}%n", path, e.getMessage());
                    }
                }
            }
        }
    }

    /**
     * Renames a specific file in the specified folder.
     *
     * @param folderPath the path of the folder containing the file to rename
     * @param oldName    the current name of the file
     * @param newName    the new name for the file
     * @throws IOException if an I/O error occurs
     */
    public static void renameFileInFolder(String folderPath, String oldName, String newName) throws IOException {
        Path sourcePath = Paths.get(folderPath, oldName);
        Path targetPath = Paths.get(folderPath, newName);
        Files.move(sourcePath, targetPath);
    }

    /**
     * Moves a single file from the source to the destination directory.
     *
     * @param sourceFilePath  The path of the source file.
     * @param destinationPath The path of the destination directory.
     */
    public static void moveFile(String sourceFilePath, String destinationPath) {
        // Create Path objects for the source file and destination directory
        Path sourceFile = Paths.get(sourceFilePath);
        Path destinationDir = Paths.get(destinationPath);
        Path destinationFile = destinationDir.resolve(sourceFile.getFileName());

        // Check if the source file exists and is a file
        if (Files.exists(sourceFile) && Files.isRegularFile(sourceFile)) {
            try {
                // Delete the destination file if it exists
                deleteDestinationFileIfExists(destinationFile);

                // Move the file to the destination directory
                Files.move(sourceFile, destinationFile);
            } catch (IOException e) {
                // Wrap and rethrow the exception
                throw CustomException.wrap(e);
            }
        } else {
            throw new IllegalArgumentException("Source file does not exist or is not a regular file.");
        }
    }

    /**
     * Deletes the destination file if it exists.
     *
     * @param destinationFile The path of the destination file.
     * @throws IOException If an error occurs while deleting the file.
     */
    private static void deleteDestinationFileIfExists(Path destinationFile) throws IOException {
        if (Files.exists(destinationFile)) {
            try {
                Files.delete(destinationFile);
            } catch (IOException e) {
                // Catch and throw with a clearer error message
                throw new IOException("Failed to delete existing destination file: " + destinationFile, e);
            }
        }
    }

    /**
     * Moves all files from the source directory to the destination directory.
     *
     * @param sourcePath      The path of the source directory.
     * @param destinationPath The path of the destination directory.
     * @throws RuntimeException If an error occurs while moving the files.
     */
    public static void moveFiles(String sourcePath, String destinationPath) {
        // Create File objects for source and destination directories
        File sourceDir = new File(sourcePath);
        File destinationDir = new File(destinationPath);

        // Iterate over files in source directory
        File[] files = sourceDir.listFiles();
        if (files != null) {
            for (File file : files) {
                // Move each file to the destination directory using moveFile
                if (file.isFile()) {
                    moveFile(file.getAbsolutePath(), destinationDir.getAbsolutePath());
                }
            }
        }
    }
}

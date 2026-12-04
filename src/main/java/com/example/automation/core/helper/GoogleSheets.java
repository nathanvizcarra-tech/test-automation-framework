package com.example.automation.core.helper;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utility class for reading from and writing to Google Sheets using a service account.
 */
public class GoogleSheets {
    private static final String APPLICATION_NAME = "Google Sheets API Java Integration";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList(SheetsScopes.SPREADSHEETS);

    private GoogleSheets() {
        // Prevent instantiation
    }

    /**
     * Loads service account credentials from the configured JSON file and returns an HttpRequestInitializer.
     *
     * @return Authenticated request initializer.
     * @throws IOException If the credentials file cannot be loaded.
     */
    private static HttpRequestInitializer getCredentials() throws IOException {
        InputStream in = GoogleSheets.class.getClassLoader().getResourceAsStream(Constants.GOOGLE_SHEET_CREDENTIALS_PATH);
        if (in == null) {
            throw new FileNotFoundException("Service account file not found: " + Constants.GOOGLE_SHEET_CREDENTIALS_PATH);
        }

        GoogleCredentials credentials = GoogleCredentials.fromStream(in).createScoped(SCOPES);

        return new HttpCredentialsAdapter(credentials);
    }

    /**
     * Reads data from a specified range in a Google Sheet.
     *
     * @param spreadsheetId The ID of the spreadsheet.
     * @param range         The A1 notation of the range to retrieve.
     * @return 2D list of cell values, padded with empty strings for consistent row lengths.
     * @throws IOException              If the API request fails.
     * @throws GeneralSecurityException If the HTTP transport setup fails.
     */
    public static List<List<Object>> read(String spreadsheetId, String range) throws IOException, GeneralSecurityException {
        final NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        Sheets service = new Sheets.Builder(httpTransport, JSON_FACTORY, getCredentials()).setApplicationName(APPLICATION_NAME).build();

        ValueRange response = service.spreadsheets().values().get(spreadsheetId, range).execute();

        List<List<Object>> values = response.getValues();
        int maxRowLength = values.stream().mapToInt(List::size).max().orElse(0);

        List<List<Object>> paddedValues = new ArrayList<>();
        for (List<Object> row : values) {
            List<Object> paddedRow = new ArrayList<>(row);
            while (paddedRow.size() < maxRowLength) {
                paddedRow.add("");
            }
            paddedValues.add(paddedRow);
        }

        return paddedValues;
    }

    /**
     * Writes data to a specified range in a Google Sheet.
     *
     * @param spreadsheetId The ID of the spreadsheet.
     * @param range         The A1 notation of the range to update.
     * @param values        The 2D list of values to write.
     * @throws IOException              If the API request fails.
     * @throws GeneralSecurityException If the HTTP transport setup fails.
     */
    public static void write(String spreadsheetId, String range, List<List<Object>> values) throws IOException, GeneralSecurityException {
        final NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        Sheets service = new Sheets.Builder(httpTransport, JSON_FACTORY, getCredentials()).setApplicationName(APPLICATION_NAME).build();

        ValueRange body = new ValueRange().setValues(values);
        service.spreadsheets().values().update(spreadsheetId, range, body).setValueInputOption("USER_ENTERED").execute();
    }
}

package com.example.dataoxtask.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class GoogleSheetsService {

    @Value("${google.sheets.spreadsheet-id}")
    private String spreadsheetId;
    @Value("${google.credentials.json}")
    private String googleCredentialsJson;

    private static final String APPLICATION_NAME = "TechJobs Parser";
    private static final GsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    public void logParsingStats(LocalDateTime startTime, LocalDateTime endTime, int parsedCount) {
        try {

            if (googleCredentialsJson == null || googleCredentialsJson.isBlank()) {
                log.error("Google credentials environment variable is missing.");
                return;
            }

            InputStream in = new ByteArrayInputStream(googleCredentialsJson.getBytes(StandardCharsets.UTF_8));

            GoogleCredential credential = GoogleCredential.fromStream(in)
                    .createScoped(Collections.singleton(SheetsScopes.SPREADSHEETS));

            Sheets sheetsService = new Sheets.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(), JSON_FACTORY, credential)
                    .setApplicationName(APPLICATION_NAME)
                    .build();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            List<List<Object>> values = List.of(
                    Arrays.asList(startTime.format(formatter), endTime.format(formatter), parsedCount)
            );

            ValueRange body = new ValueRange().setValues(values);

            sheetsService.spreadsheets().values()
                    .append(spreadsheetId, "Аркуш1!A:C", body)
                    .setValueInputOption("USER_ENTERED")
                    .execute();

            log.info("Statistics successfully written to Google Sheets");

        } catch (Exception e) {
            log.error("Error writing to Google Sheets", e);
        }
    }
}
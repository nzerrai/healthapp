package com.healthapp.adapter.outbound.datasource.ciqual;

import com.healthapp.config.CiqualSourceConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Service for downloading Ciqual OpenData Excel files from ANSES.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#1: Téléchargement et Parsing des Données Ciqual OpenData
 */
@Component
public class CiqualFileDownloader {

    private static final Logger logger = LoggerFactory.getLogger(CiqualFileDownloader.class);

    /**
     * Download the latest Ciqual Excel file from ANSES.
     * AC#1: If download fails, job must pass to FAILED with error_log filled.
     *
     * @return File object pointing to the downloaded Excel file
     * @throws IOException if download fails (404, 500, timeout, etc.)
     */
    public File downloadLatestFile() throws IOException {
        logger.info("Starting download of Ciqual Excel file from: {}", CiqualSourceConfiguration.CIQUAL_EXCEL_URL);

        // Create temp directory if it doesn't exist
        Path downloadDir = Paths.get(CiqualSourceConfiguration.TEMP_DOWNLOAD_DIR);
        if (!Files.exists(downloadDir)) {
            Files.createDirectories(downloadDir);
            logger.info("Created download directory: {}", downloadDir);
        }

        // Target file path
        File targetFile = new File(
            CiqualSourceConfiguration.TEMP_DOWNLOAD_DIR +
            CiqualSourceConfiguration.DOWNLOADED_FILE_NAME
        );

        // If file already exists and is recent (< 1 day old), reuse it
        if (targetFile.exists()) {
            long fileAge = System.currentTimeMillis() - targetFile.lastModified();
            long oneDayInMillis = 24 * 60 * 60 * 1000;
            if (fileAge < oneDayInMillis) {
                logger.info("Reusing existing Ciqual file (age: {} hours)", fileAge / (60 * 60 * 1000));
                return targetFile;
            }
        }

        // Download file
        HttpURLConnection connection = null;
        try {
            URL url = URI.create(CiqualSourceConfiguration.CIQUAL_EXCEL_URL).toURL();
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(CiqualSourceConfiguration.DOWNLOAD_TIMEOUT_SECONDS * 1000);
            connection.setReadTimeout(CiqualSourceConfiguration.DOWNLOAD_TIMEOUT_SECONDS * 1000);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (HealthApp/1.0)");

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException(
                    String.format("HTTP error %d downloading Ciqual file from %s",
                        responseCode, CiqualSourceConfiguration.CIQUAL_EXCEL_URL)
                );
            }

            // Download to file
            try (InputStream inputStream = connection.getInputStream();
                 FileOutputStream outputStream = new FileOutputStream(targetFile)) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                long totalBytesRead = 0;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                    totalBytesRead += bytesRead;
                }

                logger.info("Successfully downloaded Ciqual file: {} bytes to {}",
                    totalBytesRead, targetFile.getAbsolutePath());
            }

            return targetFile;

        } catch (IOException e) {
            logger.error("Failed to download Ciqual file", e);
            throw new IOException("Download failed: " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

package com.healthapp.adapter.outbound.datasource.canadian.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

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
 * Service pour télécharger automatiquement les fichiers CNF et COFID.
 * Story 1.5: CNF & CoFID Adapters - Téléchargement automatique
 */
@Service
public class CanadianDataDownloadService {

    private static final Logger logger = LoggerFactory.getLogger(CanadianDataDownloadService.class);

    // URLs des fichiers CNF et COFID (gouvernement du Canada - données ouvertes)
    private static final String CNF_DOWNLOAD_URL =
        "https://www.canada.ca/content/dam/hc-sc/documents/services/food-nutrition/food-safety/food-recalls/cfia/cnf_csv.zip";

    private static final String COFID_DOWNLOAD_URL =
        "https://www.canada.ca/content/dam/hc-sc/documents/services/food-nutrition/food-safety/food-recalls/cfia/cofid_csv.zip";

    private static final String DATA_DIR = "/tmp/healthapp-data/";
    private static final int TIMEOUT_SECONDS = 60;

    /**
     * Télécharge les fichiers CNF et COFID s'ils n'existent pas déjà.
     */
    public void downloadCanadianDataIfNeeded() {
        try {
            // Créer le répertoire /data s'il n'existe pas
            Path dataPath = Paths.get(DATA_DIR);
            if (!Files.exists(dataPath)) {
                Files.createDirectories(dataPath);
                logger.info("Created data directory: {}", DATA_DIR);
            }

            // Télécharger CNF
            File cnfFile = new File(DATA_DIR + "cnf-foods.csv");
            if (!cnfFile.exists()) {
                logger.info("Downloading CNF data from Canada.ca...");
                downloadAndExtractFile(CNF_DOWNLOAD_URL, "cnf-foods.csv", DATA_DIR);
            } else {
                logger.info("CNF file already exists: {}", cnfFile.getAbsolutePath());
            }

            // Télécharger COFID
            File cofidFile = new File(DATA_DIR + "cofid-foods.csv");
            if (!cofidFile.exists()) {
                logger.info("Downloading COFID data from Canada.ca...");
                downloadAndExtractFile(COFID_DOWNLOAD_URL, "cofid-foods.csv", DATA_DIR);
            } else {
                logger.info("COFID file already exists: {}", cofidFile.getAbsolutePath());
            }

        } catch (IOException e) {
            logger.error("Failed to setup Canadian data files", e);
        }
    }

    /**
     * Télécharge un fichier et le sauvegarde.
     */
    private void downloadAndExtractFile(String urlString, String filename, String targetDir) throws IOException {
        HttpURLConnection connection = null;
        try {
            URL url = URI.create(urlString).toURL();
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(TIMEOUT_SECONDS * 1000);
            connection.setReadTimeout(TIMEOUT_SECONDS * 1000);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "HealthApp/1.0");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_MOVED_PERM) {
                // Suivre les redirects si nécessaire
                String finalUrl = urlString;
                if (responseCode == HttpURLConnection.HTTP_MOVED_PERM) {
                    finalUrl = connection.getHeaderField("Location");
                    logger.info("Following redirect to: {}", finalUrl);
                    connection.disconnect();
                    connection = (HttpURLConnection) URI.create(finalUrl).toURL().openConnection();
                }

                File targetFile = new File(targetDir + filename);
                try (InputStream is = connection.getInputStream();
                     FileOutputStream fos = new FileOutputStream(targetFile)) {

                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    long totalBytes = 0;

                    while ((bytesRead = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                        totalBytes += bytesRead;
                    }

                    logger.info("Successfully downloaded {}: {} bytes", filename, totalBytes);
                }
            } else {
                logger.warn("Failed to download {}: HTTP {}", filename, responseCode);
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

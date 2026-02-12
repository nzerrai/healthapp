package com.healthapp.adapter.outbound.datasource.canadian.config;

import com.healthapp.adapter.outbound.datasource.canadian.service.CanadianDataDownloadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Initializer pour télécharger automatiquement les données CNF et COFID au démarrage.
 */
@Component
public class CanadianDataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(CanadianDataInitializer.class);
    private final CanadianDataDownloadService downloadService;

    public CanadianDataInitializer(CanadianDataDownloadService downloadService) {
        this.downloadService = downloadService;
    }

    /**
     * Déclenche le téléchargement des données Canadian au démarrage de l'application.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeCanadianData() {
        logger.info("Initializing Canadian data (CNF & COFID)...");
        try {
            downloadService.downloadCanadianDataIfNeeded();
            logger.info("Canadian data initialization completed successfully");
        } catch (Exception e) {
            logger.warn("Canadian data initialization completed with warnings", e);
            // On ne bloque pas le démarrage de l'app si le téléchargement échoue
        }
    }
}

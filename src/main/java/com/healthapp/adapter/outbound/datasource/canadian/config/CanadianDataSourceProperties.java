package com.healthapp.adapter.outbound.datasource.canadian.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for Canadian data sources (CNF & CoFID).
 * Loads properties from application.properties with prefix "canadian.".
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
@Component
@ConfigurationProperties(prefix = "canadian")
public class CanadianDataSourceProperties {

    private Cnf cnf = new Cnf();
    private Cofid cofid = new Cofid();
    private Double dedupThreshold = 0.85;
    private Double energyThreshold = 0.90;
    private Double micronutrientThreshold = 0.85;
    private Integer batchSize = 1000;
    private Integer threadPoolSize = 4;

    /**
     * CNF-specific properties.
     */
    public static class Cnf {
        private String csvPath;
        private String name = "Canadian Nutrient File";
        private String description = "Canada's official nutrient database";
        private Boolean enabled = true;

        public String getCsvPath() {
            return csvPath;
        }

        public void setCsvPath(String csvPath) {
            this.csvPath = csvPath;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
    }

    /**
     * CoFID-specific properties.
     */
    public static class Cofid {
        private String csvPath;
        private String name = "Composition of Foods Integrated Dataset";
        private String description = "UK food composition database";
        private Boolean enabled = true;

        public String getCsvPath() {
            return csvPath;
        }

        public void setCsvPath(String csvPath) {
            this.csvPath = csvPath;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
    }

    // Getters and Setters

    public Cnf getCnf() {
        return cnf;
    }

    public void setCnf(Cnf cnf) {
        this.cnf = cnf;
    }

    public Cofid getCofid() {
        return cofid;
    }

    public void setCofid(Cofid cofid) {
        this.cofid = cofid;
    }

    public Double getDedupThreshold() {
        return dedupThreshold;
    }

    public void setDedupThreshold(Double dedupThreshold) {
        this.dedupThreshold = dedupThreshold;
    }

    public Double getEnergyThreshold() {
        return energyThreshold;
    }

    public void setEnergyThreshold(Double energyThreshold) {
        this.energyThreshold = energyThreshold;
    }

    public Double getMicronutrientThreshold() {
        return micronutrientThreshold;
    }

    public void setMicronutrientThreshold(Double micronutrientThreshold) {
        this.micronutrientThreshold = micronutrientThreshold;
    }

    public Integer getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(Integer batchSize) {
        this.batchSize = batchSize;
    }

    public Integer getThreadPoolSize() {
        return threadPoolSize;
    }

    public void setThreadPoolSize(Integer threadPoolSize) {
        this.threadPoolSize = threadPoolSize;
    }
}

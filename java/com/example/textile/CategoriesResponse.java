package com.example.textile;

import java.util.List;

public class CategoriesResponse {
    private String status;
    private String message;
    private SummaryData summary;
    private List<DefectTypeData> defect_types;
    private List<QualityDistributionData> quality_distribution;

    // Getters and setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public SummaryData getSummary() {
        return summary;
    }

    public void setSummary(SummaryData summary) {
        this.summary = summary;
    }

    public List<DefectTypeData> getDefect_types() {
        return defect_types;
    }

    public void setDefect_types(List<DefectTypeData> defect_types) {
        this.defect_types = defect_types;
    }

    public List<QualityDistributionData> getQuality_distribution() {
        return quality_distribution;
    }

    public void setQuality_distribution(List<QualityDistributionData> quality_distribution) {
        this.quality_distribution = quality_distribution;
    }

    public static class SummaryData {
        private int total_defects;
        private int total_scans;
        private int passed;
        private int failed;

        public int getTotal_defects() {
            return total_defects;
        }

        public void setTotal_defects(int total_defects) {
            this.total_defects = total_defects;
        }

        public int getTotal_scans() {
            return total_scans;
        }

        public void setTotal_scans(int total_scans) {
            this.total_scans = total_scans;
        }

        public int getPassed() {
            return passed;
        }

        public void setPassed(int passed) {
            this.passed = passed;
        }

        public int getFailed() {
            return failed;
        }

        public void setFailed(int failed) {
            this.failed = failed;
        }
    }

    public static class DefectTypeData {
        private String name;
        private int count;
        private double percentage;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }
    }

    public static class QualityDistributionData {
        private String quality;
        private double percentage;

        public String getQuality() {
            return quality;
        }

        public void setQuality(String quality) {
            this.quality = quality;
        }

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }
    }
}
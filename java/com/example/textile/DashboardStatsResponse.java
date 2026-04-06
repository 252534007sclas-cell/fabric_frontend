package com.example.textile;

public class DashboardStatsResponse {
    private String status;
    private DashboardData data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public DashboardData getData() {
        return data;
    }

    public void setData(DashboardData data) {
        this.data = data;
    }

    public static class DashboardData {
        private int total_scans;
        private int defects_found;
        private double defect_rate;

        public int getTotal_scans() {
            return total_scans;
        }

        public void setTotal_scans(int total_scans) {
            this.total_scans = total_scans;
        }

        public int getDefects_found() {
            return defects_found;
        }

        public void setDefects_found(int defects_found) {
            this.defects_found = defects_found;
        }

        public double getDefect_rate() {
            return defect_rate;
        }

        public void setDefect_rate(double defect_rate) {
            this.defect_rate = defect_rate;
        }
    }
}
package com.example.textile;

import java.util.List;

public class ReportResponse {
    private String status;
    private Summary summary;
    private List<DailyStat> daily_stats;

    public String getStatus() {
        return status;
    }

    public Summary getSummary() {
        return summary;
    }

    public List<DailyStat> getDaily_stats() {
        return daily_stats;
    }
}
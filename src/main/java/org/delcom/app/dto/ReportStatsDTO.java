package org.delcom.app.dto;

public class ReportStatsDTO {
    
    private long totalReports;
    private long pendingCount;
    private long inProgressCount;
    private long completedCount;

    public ReportStatsDTO(long totalReports, long pendingCount, long inProgressCount, long completedCount) {
        this.totalReports = totalReports;
        this.pendingCount = pendingCount;
        this.inProgressCount = inProgressCount;
        this.completedCount = completedCount;
    }

    // Getters
    public long getTotalReports() { return totalReports; }
    public long getPendingCount() { return pendingCount; }
    public long getInProgressCount() { return inProgressCount; }
    public long getCompletedCount() { return completedCount; }
}
package com.myproject.dto;

import com.myproject.entity.Report.ReportType;
import java.time.LocalDate;

public class ReportRequestDTO {
    private ReportType reportType;
    private String reportName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long eventId;
    private String organizerId;
    private String format; // PDF, CSV, JSON
    private boolean includeCharts;

    // Constructors
    public ReportRequestDTO() {
    }

    public ReportRequestDTO(ReportType reportType, String reportName) {
        this.reportType = reportType;
        this.reportName = reportName;
    }

    // Getters and Setters
    public ReportType getReportType() {
        return reportType;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(String organizerId) {
        this.organizerId = organizerId;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public boolean isIncludeCharts() {
        return includeCharts;
    }

    public void setIncludeCharts(boolean includeCharts) {
        this.includeCharts = includeCharts;
    }
}


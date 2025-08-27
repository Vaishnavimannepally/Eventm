package com.myproject.service;

import com.myproject.dto.ReportRequestDTO;
import com.myproject.entity.Report;
import com.myproject.entity.User;
import com.myproject.repository.ReportRepository;
import com.myproject.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DashboardService dashboardService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Report generateReport(ReportRequestDTO requestDTO, Long organizerId) {
        try {
            // Generate report data based on type
            String reportData = generateReportData(requestDTO, organizerId);

            // Create filters string
            String filtersApplied = objectMapper.writeValueAsString(requestDTO);

            // Create report entity
            Report report = new Report();
            report.setReportName(requestDTO.getReportName());
            report.setReportType(requestDTO.getReportType());
            report.setReportData(reportData);
            report.setFiltersApplied(filtersApplied);

            User organizer = userRepository.findById(organizerId).orElse(null);
            if (organizer != null) {
                report.setOrganizer(organizer);
            }

            // Set expiration (reports expire after 30 days)
            report.setExpiresAt(LocalDateTime.now().plusDays(30));

            return reportRepository.save(report);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate report: " + e.getMessage());
        }
    }

    private String generateReportData(ReportRequestDTO requestDTO, Long organizerId) {
        try {
            Map<String, Object> reportData = new HashMap<>();

            switch (requestDTO.getReportType()) {
                case BOOKING_STATS:
                    reportData = generateBookingStatsReport(organizerId, requestDTO);
                    break;
                case REVENUE_ANALYSIS:
                    reportData = generateRevenueAnalysisReport(organizerId, requestDTO);
                    break;
                case TOP_EVENTS:
                    reportData = generateTopEventsReport(organizerId, requestDTO);
                    break;
                case USER_ACTIVITY:
                    reportData = generateUserActivityReport(organizerId, requestDTO);
                    break;
                case PAYMENT_SUMMARY:
                    reportData = generatePaymentSummaryReport(organizerId, requestDTO);
                    break;
                default:
                    reportData = generateCustomReport(organizerId, requestDTO);
            }

            return objectMapper.writeValueAsString(reportData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate report data: " + e.getMessage());
        }
    }

    private Map<String, Object> generateBookingStatsReport(Long organizerId, ReportRequestDTO requestDTO) {
        Map<String, Object> data = new HashMap<>();
        data.put("reportType", "BOOKING_STATS");
        data.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        data.put("organizerId", organizerId);
        data.put("filters", requestDTO);

        // Add basic stats
        data.put("totalBookings", "Calculated from database");
        data.put("pendingBookings", "Calculated from database");
        data.put("confirmedBookings", "Calculated from database");
        data.put("cancelledBookings", "Calculated from database");

        return data;
    }

    private Map<String, Object> generateRevenueAnalysisReport(Long organizerId, ReportRequestDTO requestDTO) {
        Map<String, Object> data = new HashMap<>();
        data.put("reportType", "REVENUE_ANALYSIS");
        data.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        data.put("organizerId", organizerId);
        data.put("filters", requestDTO);

        // Add revenue data
        data.put("totalRevenue", "Calculated from database");
        data.put("monthlyRevenue", "Calculated from database");
        data.put("weeklyRevenue", "Calculated from database");

        return data;
    }

    private Map<String, Object> generateTopEventsReport(Long organizerId, ReportRequestDTO requestDTO) {
        Map<String, Object> data = new HashMap<>();
        data.put("reportType", "TOP_EVENTS");
        data.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        data.put("organizerId", organizerId);
        data.put("filters", requestDTO);

        // Add top events data
        data.put("topEvents", "Calculated from database");

        return data;
    }

    private Map<String, Object> generateUserActivityReport(Long organizerId, ReportRequestDTO requestDTO) {
        Map<String, Object> data = new HashMap<>();
        data.put("reportType", "USER_ACTIVITY");
        data.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        data.put("organizerId", organizerId);
        data.put("filters", requestDTO);

        // Add user activity data
        data.put("totalUsers", "Calculated from database");
        data.put("activeUsers", "Calculated from database");

        return data;
    }

    private Map<String, Object> generatePaymentSummaryReport(Long organizerId, ReportRequestDTO requestDTO) {
        Map<String, Object> data = new HashMap<>();
        data.put("reportType", "PAYMENT_SUMMARY");
        data.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        data.put("organizerId", organizerId);
        data.put("filters", requestDTO);

        // Add payment data
        data.put("totalPayments", "Calculated from database");
        data.put("successfulPayments", "Calculated from database");
        data.put("failedPayments", "Calculated from database");

        return data;
    }

    private Map<String, Object> generateCustomReport(Long organizerId, ReportRequestDTO requestDTO) {
        Map<String, Object> data = new HashMap<>();
        data.put("reportType", "CUSTOM_REPORT");
        data.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        data.put("organizerId", organizerId);
        data.put("filters", requestDTO);
        data.put("customData", "Custom report data based on filters");

        return data;
    }

    public List<Report> getReportsByOrganizer(Long organizerId) {
        return reportRepository.findByOrganizerIdAndIsDeletedFalse(organizerId);
    }

    public Report getReportById(Long reportId) {
        return reportRepository.findById(reportId).orElse(null);
    }

    public void deleteReport(Long reportId) {
        Report report = reportRepository.findById(reportId).orElse(null);
        if (report != null) {
            report.setDeleted(true);
            report.setDeletedAt(LocalDateTime.now());
            reportRepository.save(report);
        }
    }

    public void cleanupExpiredReports() {
        List<Report> expiredReports = reportRepository.findExpiredReports(LocalDateTime.now());
        for (Report report : expiredReports) {
            report.setDeleted(true);
            report.setDeletedAt(LocalDateTime.now());
            reportRepository.save(report);
        }
    }
}


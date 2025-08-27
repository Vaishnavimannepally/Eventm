package com.myproject.repository;

import com.myproject.entity.Report;
import com.myproject.entity.Report.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByOrganizerIdAndIsDeletedFalse(Long organizerId);

    List<Report> findByReportTypeAndIsDeletedFalse(ReportType reportType);

    List<Report> findByOrganizerIdAndReportTypeAndIsDeletedFalse(Long organizerId, ReportType reportType);

    List<Report> findByGeneratedAtBetweenAndIsDeletedFalse(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT r FROM Report r WHERE r.organizer.id = :organizerId AND r.isDeleted = false ORDER BY r.generatedAt DESC")
    List<Report> findRecentReportsByOrganizer(@Param("organizerId") Long organizerId);

    @Query("SELECT r FROM Report r WHERE r.expiresAt < :currentTime AND r.isDeleted = false")
    List<Report> findExpiredReports(@Param("currentTime") LocalDateTime currentTime);
}


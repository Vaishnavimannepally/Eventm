package com.myproject.controller;

import com.myproject.dto.DashboardStatsDTO;
import com.myproject.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/stats/{organizerId}")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats(@PathVariable Long organizerId) {
        try {
            DashboardStatsDTO stats = dashboardService.getDashboardStats(organizerId);
            if (stats == null) {
                return ResponseEntity.notFound().build(); // 404 if no data
            }
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace(); // or use logger
            return ResponseEntity.internalServerError().body(null);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getDashboardStatsByQuery(@RequestParam Long organizerId) {
        try {
            DashboardStatsDTO stats = dashboardService.getDashboardStats(organizerId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace(); // or use logger
            return ResponseEntity.internalServerError().body(null);
        }
    }
}

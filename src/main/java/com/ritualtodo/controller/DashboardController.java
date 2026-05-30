package com.ritualtodo.controller;

import com.ritualtodo.dto.DashboardDTO;
import com.ritualtodo.service.DashboardService;
import com.ritualtodo.service.GuruAIService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final GuruAIService guruAIService;

    public DashboardController(DashboardService dashboardService, GuruAIService guruAIService) {
        this.dashboardService = dashboardService;
        this.guruAIService = guruAIService;
    }

    /** GET /api/dashboard — returns today's stats, Guru AI insight, and motivational quote. */
    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard(@AuthenticationPrincipal Long userId) {
        DashboardDTO dashboard = dashboardService.buildDashboard(userId, LocalDate.now());
        return ResponseEntity.ok(dashboard);
    }

    /** POST /api/dashboard/guru-chat — chatbot endpoint */
    @PostMapping("/guru-chat")
    public ResponseEntity<Map<String, String>> guruChat(@RequestBody Map<String, String> body) {
        String message = body.getOrDefault("message", "");
        String reply = guruAIService.chat(message);
        return ResponseEntity.ok(Map.of("reply", reply));
    }
}

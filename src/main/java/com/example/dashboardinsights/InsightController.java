package com.example.dashboardinsights;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/insights")
public class InsightController {

    private final InsightService insightService;

    public InsightController(InsightService insightService) {
        this.insightService = insightService;
    }

    @GetMapping
    public InsightResponse generate(
            @RequestParam String season,
            @RequestParam String cell,
            @RequestParam String country,
            @RequestParam String supplier) {

        return insightService.generate(
                new DashboardFilter(season, cell, country, supplier));
    }

    @PostMapping("/batch")
    public List<InsightResponse> generateBatch(
            @RequestBody List<DashboardFilter> filtersList) {
        return insightService.generateBatch(filtersList);
    }
}

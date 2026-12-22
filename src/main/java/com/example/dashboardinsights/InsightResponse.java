package com.example.dashboardinsights;

import java.util.List;

public record InsightResponse(
        DashboardFilter filters,
        DashboardData current,
        DashboardData previous,
        List<String> insights,
        String generatedBy,
        String warning
) {
}

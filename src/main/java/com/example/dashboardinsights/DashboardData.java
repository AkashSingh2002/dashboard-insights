package com.example.dashboardinsights;

public record DashboardData(
        String season,
        String cell,
        String country,
        String supplier,
        String period,
        Double totalProduction,
        Double totalRevenue,
        Double defectRate,
        Double productionEfficiency,
        Double supplierPerformance
) {
}

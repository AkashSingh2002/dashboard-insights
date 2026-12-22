package com.example.dashboardinsights;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

@Service
public class InsightService {

    private final DashboardDataLoader loader;
    private final AiInsightGenerator aiInsightGenerator;

    public InsightService(
            DashboardDataLoader loader,
            AiInsightGenerator aiInsightGenerator) {
        this.loader = loader;
        this.aiInsightGenerator = aiInsightGenerator;
    }

    public InsightResponse generate(DashboardFilter filters) {
        validate(filters);

        List<DashboardData> matches = loader.load().stream()
                .filter(row -> matches(row, filters))
                .toList();

        DashboardData current = findPeriod(matches, "Current", filters);
        DashboardData previous = findPeriod(matches, "Previous", filters);
        List<String> ruleBasedInsights = analyze(current, previous);
        AiInsightGenerator.GeneratedInsights generated =
                aiInsightGenerator.generate(current, previous, ruleBasedInsights);

        return new InsightResponse(
                filters,
                current,
                previous,
                generated.insights(),
                generated.generatedBy(),
                generated.warning());
    }

    public List<InsightResponse> generateBatch(List<DashboardFilter> filtersList) {
        List<InsightResponse> responses = new ArrayList<>();
        for (DashboardFilter filters : filtersList) {
            responses.add(generate(filters));
        }
        return responses;
    }

    private DashboardData findPeriod(
            List<DashboardData> matches,
            String period,
            DashboardFilter filters) {

        List<DashboardData> periodRows = matches.stream()
                .filter(row -> row.period().equals(period))
                .toList();

        if (periodRows.size() != 1) {
            throw new IllegalArgumentException(
                    "Expected one " + period + " record for "
                            + filters + ", but found " + periodRows.size());
        }

        return periodRows.get(0);
    }

    private boolean matches(DashboardData row, DashboardFilter filters) {
        return row.season().equalsIgnoreCase(filters.season())
                && row.cell().equalsIgnoreCase(filters.cell())
                && row.country().equalsIgnoreCase(filters.country())
                && row.supplier().equalsIgnoreCase(filters.supplier());
    }

    private List<String> analyze(DashboardData current, DashboardData previous) {
        List<String> insights = new ArrayList<>();

        addChange(insights, "Total production",
                current.totalProduction(), previous.totalProduction(),
                true, true);
        addChange(insights, "Total revenue",
                current.totalRevenue(), previous.totalRevenue(),
                true, true);
        addChange(insights, "Defect rate",
                current.defectRate(), previous.defectRate(),
                false, false);
        addChange(insights, "Production efficiency",
                current.productionEfficiency(), previous.productionEfficiency(),
                true, false);
        addChange(insights, "Supplier performance",
                current.supplierPerformance(), previous.supplierPerformance(),
                true, false);

        return insights;
    }

    private void addChange(
            List<String> insights,
            String metricName,
            Double current,
            Double previous,
            boolean higherIsBetter,
            boolean percentageChange) {

        if (current == null || previous == null) {
            insights.add(metricName + " comparison is unavailable because one value is missing.");
            return;
        }

        double difference = current - previous;
        String direction = difference > 0 ? "increased" : "decreased";
        if (difference == 0) {
            insights.add(metricName + " remained stable at " + format(current) + ".");
            return;
        }

        String changeText;
        if (percentageChange) {
            if (previous == 0) {
                insights.add(metricName
                        + " percentage comparison is unavailable because previous value is zero.");
                return;
            }
            double percent = Math.abs(difference / previous * 100);
            changeText = format(percent) + "%";
        } else {
            double points = Math.abs(difference);
            changeText = format(points) + (points == 1 ? " point" : " points");
        }

        String concern = "";
        if ((higherIsBetter && difference < 0) || (!higherIsBetter && difference > 0)) {
            concern = " This is a concern.";
        } else if ((higherIsBetter && difference > 0)
                || (!higherIsBetter && difference < 0)) {
            concern = " This is an improvement.";
        }

        insights.add(metricName + " " + direction + " by " + changeText
                + " from " + format(previous) + " to " + format(current) + "."
                + concern);
    }

    private String format(double value) {
        return String.format(Locale.US, "%.2f", value)
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");
    }

    private void validate(DashboardFilter filters) {
        if (filters == null
                || isBlank(filters.season())
                || isBlank(filters.cell())
                || isBlank(filters.country())
                || isBlank(filters.supplier())) {
            throw new IllegalArgumentException(
                    "Season, cell, country and supplier must all be provided");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

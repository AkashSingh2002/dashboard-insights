package com.example.dashboardinsights;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class DashboardDataLoader {

    public List<DashboardData> load() {
        List<DashboardData> rows = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("dashboard_data.csv").getInputStream(),
                StandardCharsets.UTF_8))) {

            reader.readLine();
            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] values = line.split(",", -1);
                if (values.length != 10) {
                    throw new IllegalArgumentException(
                            "CSV line " + lineNumber + " must have 10 fields");
                }

                if (values[0].trim().isEmpty()
                        || values[1].trim().isEmpty()
                        || values[2].trim().isEmpty()
                        || values[3].trim().isEmpty()) {
                    throw new IllegalArgumentException(
                            "CSV line " + lineNumber + " has a missing filter value");
                }

                String period = values[4].trim();
                if (!period.equals("Current") && !period.equals("Previous")) {
                    throw new IllegalArgumentException(
                            "CSV line " + lineNumber + " has invalid period: " + period);
                }

                rows.add(new DashboardData(
                        values[0].trim(),
                        values[1].trim(),
                        values[2].trim(),
                        values[3].trim(),
                        period,
                        parseOptional(values[5], lineNumber, "total_production"),
                        parseOptional(values[6], lineNumber, "total_revenue"),
                        parseOptional(values[7], lineNumber, "defect_rate"),
                        parseOptional(values[8], lineNumber, "production_efficiency"),
                        parseOptional(values[9], lineNumber, "supplier_performance")));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read dashboard_data.csv", exception);
        }

        return rows;
    }

    private Double parseOptional(String value, int lineNumber, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            double number = Double.parseDouble(value.trim());
            if (number < 0) {
                throw new IllegalArgumentException(
                        "CSV line " + lineNumber + " has a negative " + fieldName
                                + ": " + value);
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "CSV line " + lineNumber + " has invalid " + fieldName + ": " + value,
                    exception);
        }
    }
}

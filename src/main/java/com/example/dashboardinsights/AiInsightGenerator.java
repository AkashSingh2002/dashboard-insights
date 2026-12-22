package com.example.dashboardinsights;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiInsightGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiInsightGenerator.class);

    private final ChatClient chatClient;
    private final boolean enabled;

    public AiInsightGenerator(
            ChatClient.Builder chatClientBuilder,
            @Value("${ai.insights.enabled:false}") boolean enabled) {
        this.chatClient = chatClientBuilder.build();
        this.enabled = enabled;
    }

    public GeneratedInsights generate(
            DashboardData current,
            DashboardData previous,
            List<String> ruleBasedInsights) {

        if (!enabled) {
            return new GeneratedInsights(ruleBasedInsights, "Rule-based analysis", null);
        }

        String prompt = """
                Use only the dashboard values below. Do not invent facts or compare
                with any other period. Write 3 short business insights as separate lines.
                The existing rule-based facts are included for correctness.

                Current: %s
                Previous: %s
                Existing facts: %s
                """.formatted(current, previous, String.join(" | ", ruleBasedInsights));

        try {
            String response = chatClient.prompt(prompt).call().content();
            List<String> insights = response.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .toList();

            if (!isSupported(response, insights)) {
                return new GeneratedInsights(
                        ruleBasedInsights,
                        "Rule-based fallback",
                        "Spring AI response was not supported by the dashboard metrics.");
            }

            return new GeneratedInsights(insights, "Spring AI", null);
        } catch (RuntimeException exception) {
            LOGGER.warn("Spring AI insight generation failed; using rule-based fallback",
                    exception);
            return new GeneratedInsights(
                    ruleBasedInsights,
                    "Rule-based fallback",
                    "Spring AI was unavailable; rule-based analysis was used.");
        }
    }

    private boolean isSupported(String response, List<String> insights) {
        if (insights.size() < 3) {
            return false;
        }

        String lowerResponse = response.toLowerCase();
        String[] metricNames = {
                "total production",
                "total revenue",
                "defect rate",
                "production efficiency",
                "supplier performance"
        };

        int supportedMetricCount = 0;
        for (String metricName : metricNames) {
            if (lowerResponse.contains(metricName)) {
                supportedMetricCount++;
            }
        }

        return supportedMetricCount >= 3;
    }

    public record GeneratedInsights(
            List<String> insights,
            String generatedBy,
            String warning
    ) {
    }
}

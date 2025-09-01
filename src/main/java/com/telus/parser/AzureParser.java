package com.telus.parser;

import com.telus.model.Metric;
import com.telus.model.NormalizeReport;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class AzureParser implements ProviderParser {

    private final NormalizeReportStatsCollector statsCollector;
    public static final String COMMA_SEPARATOR = ",";
    public static final int NUMBER_OF_RECORDS = 4;

    public AzureParser() {
        this.statsCollector = new NormalizeReportStatsCollector();
    }

    @Override
    public List<Metric> parse(String payload) {
        return readMetricsFromJson(payload)
                .stream()
                .map(this::normalize)
                .toList();
    }

    public record AzureMetric(String vm, String ts, double cpu, double mem) {
    }

    private List<AzureMetric> readMetricsFromJson(String json) {
        List<AzureMetric> azureMetrics = new ArrayList<>();
        List<List<String>> records = json.lines()
                .skip(1)
                .map(line -> Arrays.asList(line.split(COMMA_SEPARATOR)))
                .toList();

        records.forEach(list -> {
            if (list.size() == NUMBER_OF_RECORDS) {
                Double cpu = safeParseDouble(list.get(2));
                Double mem = safeParseDouble(list.get(3));
                if (cpu != null && mem != null) {
                    azureMetrics.add(new AzureMetric(list.get(0), list.get(1), cpu, mem));
                    statsCollector.incrementSuccess();
                } else {
                    statsCollector.incrementRejected();
                    System.out.println("Cannot parse cpu or mem");
                }
            } else {
                statsCollector.incrementRejected();;
                System.out.println("willl log error");
            }
        });

        return azureMetrics;
    }

    private Double safeParseDouble(String str) {
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            System.err.println("Invalid number format: " + str);
            return null; // or return a default value like 0.0
        }
    }

    private Metric normalize(AzureMetric azureMetric) {
        return new Metric(
                azureMetric.vm,
                Instant.parse(azureMetric.ts),
                azureMetric.cpu * 100,
                azureMetric.mem * 100
        );
    }

    @Override
    public NormalizeReport getReport() {
        return new NormalizeReport(
                statsCollector.getTotal().get(),
                statsCollector.getSuccess().get(),
                statsCollector.getRejected().get(),
                Collections.EMPTY_MAP);
    }

}

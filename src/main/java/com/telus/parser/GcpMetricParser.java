package com.telus.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.telus.model.Metric;
import com.telus.model.NormalizeReport;
import com.telus.utils.JsonUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class GcpMetricParser implements ProviderParser {

    private final NormalizeReportStatsCollector statsCollector;

    public GcpMetricParser() {
        this.statsCollector = new NormalizeReportStatsCollector();
    }

    public record GcpMetric(String vm, long timestamp, Metric metrics) {
        public record Metric(int cpu, int mem) {
        }
    }

    @Override
    public List<Metric> parse(String payload) {
        return readMetricsFromJson(payload)
                .stream()
                .map(this::normalize)
                .toList();
    }

    private List<GcpMetric> readMetricsFromJson(String json) {
        List<GcpMetric> metrics;

        try {
            metrics = new ArrayList<>(JsonUtils.getMapper().readValue(json, new TypeReference<>() {
            }));
            statsCollector.incrementSuccess();
        } catch (JsonProcessingException e) {
            statsCollector.incrementRejected();
            throw new RuntimeException(e);
        }

        return metrics;
    }

    private Metric normalize(GcpMetric gcpMetric) {
        return new Metric(
                gcpMetric.vm,
                Instant.ofEpochSecond(gcpMetric.timestamp),
                gcpMetric.metrics().cpu,
                gcpMetric.metrics.mem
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

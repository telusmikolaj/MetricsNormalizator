package com.telus.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.telus.model.Metric;
import com.telus.model.NormalizeReport;
import com.telus.utils.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class AwsParser implements ProviderParser {
    private static Logger logger = LogManager.getLogger(AwsParser.class);
    private final NormalizeReportStatsCollector statsCollector;

    public AwsParser() {
        this.statsCollector = new NormalizeReportStatsCollector();
    }


    @Override
    public List<Metric> parse(String payload) {
        return readMetricsFromJson(payload)
                .stream()
                .map(AwsParser::parse)
                .toList();
    }

    @Override
    public NormalizeReport getReport() {
        return new NormalizeReport(
                statsCollector.getTotal().get(),
                statsCollector.getSuccess().get(),
                statsCollector.getRejected().get(),
                Collections.EMPTY_MAP);
    }

    public record AwsMetric(String instanceId, String time, double cpuPct, double memPct) {
    }

    private List<AwsMetric> readMetricsFromJson(String json) {
        List<AwsMetric> metrics = new ArrayList<>();
        json.lines().forEach(line -> {
            try {
                metrics.add(JsonUtils.getMapper().readValue(line, AwsMetric.class));
                statsCollector.incrementSuccess();
            } catch (JsonProcessingException e) {
                statsCollector.incrementRejected();
                logger.error("Cannot parse line {}", line);
            }
        });
        return metrics;
    }

    private static Metric parse(AwsMetric awsMetric) {
        return new Metric(awsMetric.instanceId, Instant.parse(awsMetric.time), awsMetric.cpuPct, awsMetric.memPct);
    }
}

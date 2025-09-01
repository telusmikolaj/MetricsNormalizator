package com.telus.api;

import com.telus.model.Metric;
import com.telus.model.NormalizeReport;
import com.telus.model.Provider;

import java.util.List;

public interface MetricNormalizer {
    List<Metric> normalize(Provider provider, String payload);
    NormalizeReport getReport();
}

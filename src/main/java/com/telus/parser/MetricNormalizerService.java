package com.telus.parser;

import com.telus.api.MetricNormalizer;
import com.telus.model.Metric;
import com.telus.model.NormalizeReport;
import com.telus.model.Provider;

import java.util.Collections;
import java.util.List;

public final class MetricNormalizerService implements MetricNormalizer {

    private final ParserRegistry parserRegistry;
    private NormalizeReport normalizeReport;
    public MetricNormalizerService() {
        this.parserRegistry = new ParserRegistryImpl();
        this.normalizeReport = new NormalizeReport(0, 0, 0, Collections.EMPTY_MAP);
    }

    @Override
    public List<Metric> normalize(Provider provider, String payload) {
        ProviderParser providerParser = parserRegistry.get(provider);
        List<Metric> parse = providerParser.parse(payload);
        this.normalizeReport = providerParser.getReport();
        return parse;
    }

    @Override
    public NormalizeReport getReport() {
        return normalizeReport;
    }

}

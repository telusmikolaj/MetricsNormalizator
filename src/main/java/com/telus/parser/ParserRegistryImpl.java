package com.telus.parser;


import com.telus.model.Provider;

import java.util.Map;
import java.util.function.Supplier;

import static com.telus.model.Provider.*;

final class ParserRegistryImpl implements ParserRegistry {
    private final Map<Provider, Supplier<ProviderParser>> registry;

    public ParserRegistryImpl() {
        this.registry = Map.of(
                AWS, AwsParser::new,
                AZURE, AwsParser::new,
                GCP, GcpMetricParser::new
        );
    }

    @Override
    public ProviderParser get(Provider provider) {
        Supplier<ProviderParser> providerParserSupplier = registry.get(provider);
        if (providerParserSupplier == null) {
            throw  new IllegalArgumentException("No strategy found for: " + provider);
        }
        return providerParserSupplier.get();
    }
}

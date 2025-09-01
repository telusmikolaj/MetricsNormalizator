package com.telus.model;

import java.time.Instant;

public record Metric(String vmId, Instant ts, double cpu, double mem) {
}

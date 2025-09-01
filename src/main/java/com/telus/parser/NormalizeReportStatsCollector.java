package com.telus.parser;

import java.util.concurrent.atomic.AtomicInteger;

class NormalizeReportStatsCollector {
    private final AtomicInteger total;
    private final AtomicInteger success;
    private final AtomicInteger rejected;

    public NormalizeReportStatsCollector() {
        this.total = new AtomicInteger(0);
        this.success = new AtomicInteger(0);
        this.rejected = new AtomicInteger(0);
    }

    public void incrementSuccess() {
        total.incrementAndGet();
        success.incrementAndGet();
    }

    public void incrementRejected() {
        total.incrementAndGet();
        rejected.incrementAndGet();
    }

    public AtomicInteger getTotal() {
        return total;
    }

    public AtomicInteger getSuccess() {
        return success;
    }

    public AtomicInteger getRejected() {
        return rejected;
    }
}

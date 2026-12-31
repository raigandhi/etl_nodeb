package com.example.model;

import java.util.concurrent.atomic.AtomicLong;

public class CacheStatistics {

    private final AtomicLong cacheHits = new AtomicLong(0);
    private final AtomicLong cacheMisses = new AtomicLong(0);

    public void incrementHit() {
        cacheHits.incrementAndGet();
    }

    public void incrementMiss() {
        cacheMisses.incrementAndGet();
    }

    public long getCacheHits() {
        return cacheHits.get();
    }

    public long getCacheMisses() {
        return cacheMisses.get();
    }
}
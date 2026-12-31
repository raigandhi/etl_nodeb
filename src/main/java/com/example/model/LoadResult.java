package com.example.model;

public record LoadResult(
        int totalSource,
        int inserted,
        int updated,
        int skipped,
        int rejected,
        int totalHandled,
        int totalDatabase,
        long cacheHits,
        long cacheMisses
) {}

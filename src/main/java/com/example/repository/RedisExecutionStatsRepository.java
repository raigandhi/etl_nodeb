package com.example.repository;

import com.example.config.RedisConfig;
import redis.clients.jedis.JedisPooled;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class RedisExecutionStatsRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(RedisExecutionStatsRepository.class);

    private static final String KEY_PREFIX = "dte:internship:rai:etl:execution:";

    private RedisExecutionStatsRepository() {
        // Prevent object creation
    }

    public static void saveExecutionStats(
            String executionId,
            String status,
            int inserted,
            int updated,
            int skipped,
            int rejected,
            long cacheHits,
            long cacheMisses,
            long executionTimeMs
    ) {

        if (executionId == null || executionId.isBlank()) {
            throw new IllegalArgumentException("Execution ID cannot be blank");
        }

        if (!"SUCCESS".equals(status) && !"FAILED".equals(status)) {
            throw new IllegalArgumentException("Invalid execution status");
        }

        String redisKey = KEY_PREFIX + executionId;

        Map<String, String> stats = new HashMap<>();

        stats.put("execution_id", executionId);
        stats.put("status", status);
        stats.put("inserted", String.valueOf(inserted));
        stats.put("updated", String.valueOf(updated));
        stats.put("skipped", String.valueOf(skipped));
        stats.put("rejected", String.valueOf(rejected));
        stats.put("cache_hits", String.valueOf(cacheHits));
        stats.put("cache_misses", String.valueOf(cacheMisses));
        stats.put("execution_time_ms", String.valueOf(executionTimeMs));

        try {
            JedisPooled jedis = RedisConfig.getJedis();
            jedis.hset(redisKey, stats);

            logger.info("Execution statistics saved to Redis. Key: {}", redisKey);

        } catch (Exception e) {
            logger.error("Failed to save execution statistics to Redis: {}", redisKey, e);
            throw new RuntimeException("Failed to save execution statistics", e);

        }
    }

    public static Map<String, String> getExecutionStats(String executionId) {

        if (executionId == null || executionId.isBlank()) {
            throw new IllegalArgumentException("Execution ID cannot be blank");
        }

        String redisKey = KEY_PREFIX + executionId;

        try {
            JedisPooled jedis = RedisConfig.getJedis();

            Map<String, String> stats = jedis.hgetAll(redisKey);

            if (stats.isEmpty()) {
                logger.warn("Execution statistics not found: {}", redisKey);
                return stats;
            }

            logger.info("Execution statistics retrieved from Redis: {}", redisKey);
            return stats;

        } catch (Exception e) {
            logger.error("Failed to retrieve execution statistics: {}", redisKey, e);
            throw new RuntimeException("Failed to retrieve execution statistics", e);
        }
    }
}

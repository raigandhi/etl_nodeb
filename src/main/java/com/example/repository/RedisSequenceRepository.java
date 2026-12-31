package com.example.repository;

import com.example.config.RedisConfig;
import redis.clients.jedis.JedisPooled;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedisSequenceRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(RedisSequenceRepository.class);

    private static final String SEQUENCE_KEY =
            "dte:internship:rai:etl:sequence";

    public String generateExecutionId() {

        JedisPooled jedis = RedisConfig.getJedis();

        // INCR menambah nilai sequence secara atomik.
        // Jika key belum ada, Redis memulai dari 0 lalu menghasilkan 1.
        long sequence = jedis.incr(SEQUENCE_KEY);

        String executionId = String.format("ETL-%06d", sequence);

        logger.info("Generated execution ID: {}", executionId);
        return executionId;
    }
}

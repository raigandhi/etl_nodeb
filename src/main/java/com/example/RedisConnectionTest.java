package com.example;

import com.example.config.RedisConfig;
import redis.clients.jedis.JedisPooled;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedisConnectionTest {

    private static final Logger logger =
            LoggerFactory.getLogger(RedisConnectionTest.class);

    public static void main(String[] args) {

        try {
            JedisPooled jedis = RedisConfig.getJedis();

            String response = jedis.ping();

            if ("PONG".equalsIgnoreCase(response)) {
                logger.info("Redis connection test SUCCESS: {}", response);
            } else {
                logger.error("Unexpected Redis response: {}", response);
            }

        } catch (Exception e) {
            logger.error("Redis connection test FAILED", e);

        } finally {
            RedisConfig.close();
        }
    }
}

package com.example.config;

import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.JedisPooled;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedisConfig {

    private static final Logger logger =
            LoggerFactory.getLogger(RedisConfig.class);

    private static JedisPooled jedis;

    private RedisConfig() {
        // Prevent object creation
    }

    public static synchronized JedisPooled getJedis() {

        if (jedis != null) {
            return jedis;
        }

        String host = System.getenv("REDIS_HOST");
        String portValue = System.getenv("REDIS_PORT");
        String password = System.getenv("REDIS_PASSWORD");

        if (host == null || host.isBlank()) {
            throw new IllegalStateException("REDIS_HOST environment variable is not configured");
        }

        if (portValue == null || portValue.isBlank()) {
            throw new IllegalStateException("REDIS_PORT environment variable is not configured");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalStateException("REDIS_PASSWORD environment variable is not configured");
        }

        try {
            int port = Integer.parseInt(portValue);

            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("REDIS_PORT must be between 1 and 65535");
            }

            DefaultJedisClientConfig clientConfig =
                    DefaultJedisClientConfig.builder()
                            .password(password)
                            .connectionTimeoutMillis(5000)
                            .socketTimeoutMillis(5000)
                            .build();

            jedis = new JedisPooled(
                    new HostAndPort(host, port),
                    clientConfig);

            logger.info("Redis client initialized: {}:{}", host, port);
            return jedis;

        } catch (NumberFormatException e) {
            throw new IllegalStateException("REDIS_PORT must be a valid number", e);

        } catch (Exception e) {
            logger.error("Failed to initialize Redis client", e);
            throw new RuntimeException("Failed to initialize Redis connection", e
            );
        }
    }

    public static synchronized void close() {

        if (jedis != null) {
            jedis.close();
            jedis = null;

            logger.info("Redis connection pool closed");
        }
    }
}

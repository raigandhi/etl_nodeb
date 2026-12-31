package com.example.repository;

import com.example.config.RedisConfig;
import com.example.model.NodeBData;
import com.example.model.CacheStatistics;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import redis.clients.jedis.JedisPooled;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NodeBCacheRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(NodeBCacheRepository.class);

    private static final String KEY_PREFIX =
            "dte:internship:rai:nodeb:";

    private static final int CACHE_TTL = 300;

    private static final ObjectMapper objectMapper =
            new ObjectMapper();

    private NodeBCacheRepository() {
        // Prevent object creation
    }

    // 1. Menyimpan atau memperbarui NodeB di Redis
    public static void setCache(NodeBData data) {

        if (data == null || data.nodebId() == null) {
            throw new IllegalArgumentException(
                    "NodeB data and NodeB ID cannot be null"
            );
        }

        try {
            JedisPooled jedis = RedisConfig.getJedis();

            String key = KEY_PREFIX + data.nodebId();
            String json = objectMapper.writeValueAsString(data);

            jedis.setex(key, CACHE_TTL, json);

            logger.info(
                    "NodeB cache saved. ID: {}, TTL: {} seconds",
                    data.nodebId(),
                    CACHE_TTL
            );

        } catch (JsonProcessingException e) {
            logger.error(
                    "Failed to convert NodeB data to JSON. ID: {}",
                    data.nodebId(),
                    e
            );

            throw new RuntimeException(
                    "Failed to serialize NodeB cache",
                    e
            );

        } catch (Exception e) {
            logger.error(
                    "Failed to save NodeB cache. ID: {}",
                    data.nodebId(),
                    e
            );

            throw new RuntimeException(
                    "Failed to save NodeB cache",
                    e
            );
        }
    }

    // 2. Membaca NodeB dari Redis
    // Mengembalikan null jika key tidak ditemukan
    public static NodeBData getCache(Long nodebId) {

        if (nodebId == null) {
            throw new IllegalArgumentException(
                    "NodeB ID cannot be null"
            );
        }

        try {
            JedisPooled jedis = RedisConfig.getJedis();

            String key = KEY_PREFIX + nodebId;
            String json = jedis.get(key);

            if (json == null) {
                logger.debug(
                        "NodeB cache MISS. ID: {}",
                        nodebId
                );

                return null;
            }

            NodeBData data =
                    objectMapper.readValue(json, NodeBData.class);

            logger.debug(
                    "NodeB cache HIT. ID: {}",
                    nodebId
            );

            return data;

        } catch (JsonProcessingException e) {
            logger.error(
                    "Failed to deserialize NodeB cache. ID: {}",
                    nodebId,
                    e
            );

            throw new RuntimeException(
                    "Failed to deserialize NodeB cache",
                    e
            );

        } catch (Exception e) {
            logger.error(
                    "Failed to read NodeB cache. ID: {}",
                    nodebId,
                    e
            );

            throw new RuntimeException(
                    "Failed to read NodeB cache",
                    e
            );
        }
    }

    // 3. Menghapus cache NodeB
    public static void invalidateCache(Long nodebId) {

        if (nodebId == null) {
            throw new IllegalArgumentException(
                    "NodeB ID cannot be null"
            );
        }

        try {
            JedisPooled jedis = RedisConfig.getJedis();

            String key = KEY_PREFIX + nodebId;

            jedis.del(key);

            logger.info(
                    "NodeB cache invalidated. ID: {}",
                    nodebId
            );

        } catch (Exception e) {
            logger.error(
                    "Failed to invalidate NodeB cache. ID: {}",
                    nodebId,
                    e);

            throw new RuntimeException("Failed to invalidate NodeB cache", e);
        }
    }

    // 4. Membaca NodeB dari Redis, lalu MySQL jika Cache MISS
    // CacheStatistics digunakan untuk mencatat statistik per execution
    public static NodeBData getOrLoad(
            Long nodebId,
            CacheStatistics statistics
    ) {

        if (nodebId == null) {
            throw new IllegalArgumentException(
                    "NodeB ID cannot be null"
            );
        }

        if (statistics == null) {
            throw new IllegalArgumentException(
                    "Cache statistics cannot be null"
            );
        }

        NodeBData cachedData = null;
        boolean redisAvailable = true;

        // A. Periksa Redis terlebih dahulu
        try {
            cachedData = getCache(nodebId);

        } catch (Exception e) {
            // Redis error bukan Cache MISS karena hasil GET tidak diketahui
            redisAvailable = false;

            logger.warn(
                    "Redis unavailable while reading NodeB ID {}. Falling back to MySQL.",
                    nodebId,
                    e
            );
        }

        // B. Cache HIT
        if (cachedData != null) {

            statistics.incrementHit();

            logger.info(
                    "Cache HIT. NodeB ID: {}",
                    nodebId
            );

            return cachedData;
        }

        // C. Cache MISS hanya jika Redis berhasil dihubungi
        if (redisAvailable) {

            statistics.incrementMiss();

            logger.info(
                    "Cache MISS. Loading NodeB ID {} from MySQL.",
                    nodebId
            );
        }

        // D. Ambil data dari MySQL
        NodeBData databaseData =
                NodeBRepository.findById(nodebId);

        if (databaseData == null) {

            logger.warn(
                    "NodeB ID {} not found in MySQL",
                    nodebId
            );

            return null;
        }

        // E. Simpan hasil MySQL ke Redis jika Redis tersedia
        // Kegagalan cache tidak membatalkan hasil pembacaan MySQL
        if (redisAvailable) {

            try {
                setCache(databaseData);

            } catch (Exception e) {
                logger.warn(
                        "Could not cache NodeB ID {}. Returning MySQL data.",
                        nodebId,
                        e
                );
            }
        }

        return databaseData;
    }
}
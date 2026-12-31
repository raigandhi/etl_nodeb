package com.example;

import com.example.config.RedisConfig;
import com.example.repository.RedisSequenceRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedisSequenceTest {

    private static final Logger logger =
            LoggerFactory.getLogger(RedisSequenceTest.class);

    public static void main(String[] args) {

        RedisSequenceRepository sequenceRepository =
                new RedisSequenceRepository();

        try {
            for (int i = 0; i < 3; i++) {
                String executionId =
                        sequenceRepository.generateExecutionId();

                logger.info("Execution ID test result: {}", executionId);
            }

        } catch (Exception e) {
            logger.error("Redis sequence test FAILED", e);

        } finally {
            RedisConfig.close();
        }
    }
}

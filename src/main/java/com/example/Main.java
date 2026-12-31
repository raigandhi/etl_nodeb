
package com.example;

import com.example.database.CreateTable;
import com.example.config.DatabaseConnection;
import com.example.config.RedisConfig;

import com.example.etl.Extract;
import com.example.etl.Transform;
import com.example.etl.Validation;
import com.example.etl.Load;

import com.example.model.RawData;
import com.example.model.TransformResult;
import com.example.model.ValidationResult;
import com.example.model.CacheStatistics;
import com.example.model.LoadResult;

import com.example.repository.RedisExecutionStatsRepository;
import com.example.repository.ExecutionHistoryRepository;
import com.example.repository.RedisSequenceRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.FileInputStream;
import java.util.Properties;
import java.util.List;
import java.util.Map;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    private static String getSourceFilePath() {

        Properties properties = new Properties();

        try (InputStream input =
                     new FileInputStream("config/application.properties")) {

            properties.load(input);
            String sourceFile = properties.getProperty("etl.source.file");

            if (sourceFile == null || sourceFile.isBlank()) {
                throw new RuntimeException("etl.source.file is not configured");
            }

            return sourceFile.trim();

        } catch (Exception e) {
            throw new RuntimeException("Failed to load ETL source configuration", e);
        }
    }

    public static void main(String[] args) {

        String executionId = null;
        boolean executionHistoryStarted = false;

        int totalNodeB = 0;
        int totalInvalid = 0;
        int exitCode = 0;

        long executionStartTime = System.currentTimeMillis();

        LoadResult loadResult = null;
        CacheStatistics cacheStatistics = new CacheStatistics();

        try {

            logger.info("========== ETL APPLICATION STARTED ==========");

            // 1. Create Table
            CreateTable.createTable();

            // 2. Generate Execution ID menggunakan Redis
            RedisSequenceRepository sequenceRepository = new RedisSequenceRepository();

            executionId = sequenceRepository.generateExecutionId();

            logger.info("Execution ID generated: {}", executionId);

            // 3. Start Execution History di MySQL
            ExecutionHistoryRepository.startExecution(executionId);

            executionHistoryStarted = true;

            logger.info("Execution history started: {}", executionId);

            // 4. Extract
            String sourceFile = getSourceFilePath();

            logger.info("Source file: {}", sourceFile);

            List<String> records = Extract.extractRecords(sourceFile);

            // 5. Parse Records
            List<List<RawData>> allRecords = Extract.parseRecords(records);

            totalNodeB = allRecords.stream()
                    .mapToInt(List::size)
                    .sum();

            logger.info("========== EXTRACTION RESULT ==========");
            logger.info("Total parsed file sections: {}", allRecords.size());
            logger.info("Total NodeB data: {}", totalNodeB);
            logger.info("=======================================");

            // 6. Transform
            TransformResult transformResult = Transform.transformRecords(allRecords);

            // 7. Validation
            ValidationResult validationResult = Validation.validateRecords(transformResult);

            int totalValid = validationResult.validRecords().size();
            totalInvalid = validationResult.invalidRecords().size();

            logger.info("========== VALIDATION RESULT ==========");
            logger.info("Total source records: {}", totalNodeB);
            logger.info("Total valid records: {}", totalValid);
            logger.info("Total invalid records: {}", totalInvalid);

            boolean reconciliationPassed = totalNodeB == totalValid + totalInvalid;

            logger.info("Reconciliation check: {}", reconciliationPassed ? "PASSED" : "FAILED");

            if (!reconciliationPassed) {
                throw new IllegalStateException("Validation reconciliation failed");
            }

            // 8. Load
            loadResult = Load.loadData(validationResult, executionId, cacheStatistics);

            // 9. Build validation error summary
            String validationErrorMessage = null;

            if (totalInvalid > 0) {

                validationErrorMessage = validationResult.invalidRecords()
                        .stream()
                        .map(record -> String.join(
                                "; ",
                                record.rejectionReasons()
                        ))
                        .distinct()
                        .reduce(
                                "Validation rejected " + totalInvalid + " record(s): ",
                                (summary, reason) -> summary + reason + "; "
                        );
            }

            // 10. Complete Execution History
            ExecutionHistoryRepository.completeExecution(
                    executionId,
                    totalNodeB,
                    totalInvalid,
                    validationErrorMessage
            );

            // Menghitung durasi eksekusi
            long executionTimeMs =
                    System.currentTimeMillis() - executionStartTime;

// Menyimpan statistik eksekusi ke Redis
            try {
                RedisExecutionStatsRepository.saveExecutionStats(
                        executionId,
                        "SUCCESS",
                        loadResult.inserted(),
                        loadResult.updated(),
                        loadResult.skipped(),
                        loadResult.rejected(),
                        loadResult.cacheHits(),
                        loadResult.cacheMisses(),
                        executionTimeMs);

                logger.info("Execution statistics saved successfully");
                Map<String, String> savedStats =
                        RedisExecutionStatsRepository.getExecutionStats(executionId);

                logger.info("========== REDIS EXECUTION STATISTICS ==========");

                savedStats.forEach((key, value) -> logger.info("{} : {}", key, value));

                logger.info("================================================");

            } catch (Exception statsException) {
                // ETL sudah berhasil di MySQL.
                // Kegagalan penyimpanan statistik Redis tidak mengubah status ETL.
                logger.error("Failed to save execution statistics to Redis", statsException);
            }

            logger.info("Execution ID {} completed successfully", executionId);
            logger.info("========== ETL APPLICATION FINISHED ==========");

        } catch (Exception e) {
            logger.error("ETL Application Failed", e);
            exitCode = 1;

            // Menyimpan statistik jika eksekusi ETL gagal
            if (executionId != null) {

                try {
                    long executionTimeMs =
                            System.currentTimeMillis() - executionStartTime;

                    int inserted = loadResult != null
                            ? loadResult.inserted() : 0;

                    int updated = loadResult != null
                            ? loadResult.updated() : 0;

                    int skipped = loadResult != null
                            ? loadResult.skipped() : 0;

                    int rejected = loadResult != null
                            ? loadResult.rejected() : totalInvalid;

                    RedisExecutionStatsRepository.saveExecutionStats(
                            executionId,
                            "FAILED",
                            inserted,
                            updated,
                            skipped,
                            rejected,
                            cacheStatistics.getCacheHits(),
                            cacheStatistics.getCacheMisses(),
                            executionTimeMs);

                } catch (Exception statsException) {
                    logger.error("Failed to save FAILED execution statistics to Redis", statsException);
                }
            }

            // Update execution history jika sudah berhasil dibuat di MySQL
            if (executionHistoryStarted) {

                try {

                    ExecutionHistoryRepository.failExecution(
                            executionId,
                            totalNodeB,
                            totalInvalid,
                            e.getMessage());

                    logger.info("Execution ID {} marked as FAILED", executionId);

                } catch (Exception historyException) {
                    logger.error("Failed to update execution history", historyException);
                }
            }

        } finally {

            // Menutup koneksi MySQL
            DatabaseConnection.close();

            // Menutup Redis connection pool
            RedisConfig.close();

            logger.info("Database and Redis connections closed");
        }

        System.exit(exitCode);
    }
}

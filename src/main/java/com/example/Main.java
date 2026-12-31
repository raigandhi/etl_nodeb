package com.example;

import com.example.database.CreateTable;
import com.example.config.DatabaseConnection;

import com.example.etl.Extract;
import com.example.etl.Transform;
import com.example.etl.Validation;
import com.example.etl.Load;

import com.example.model.RawData;
import com.example.model.TransformResult;
import com.example.model.ValidationResult;

import com.example.repository.ExecutionHistoryRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.FileInputStream;
import java.util.Properties;

import java.util.List;

public class Main {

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

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        long executionId = 0L;
        int totalNodeB = 0;
        int totalInvalid = 0;
        int exitCode = 0;

        try {
            logger.info("========== ETL APPLICATION STARTED ==========");

            // 1. Create Table
            CreateTable.createTable();

            // 2. Start Execution History
            executionId = ExecutionHistoryRepository.startExecution();
            logger.info("Execution ID: {}", executionId);

            // 3. Extract
            String sourceFile = getSourceFilePath();
            logger.info("Source file: {}", sourceFile);

            List<String> records = Extract.extractRecords(sourceFile);

            // 4. Parse Records
            List<List<RawData>> allRecords = Extract.parseRecords(records);

            totalNodeB = allRecords.stream().mapToInt(List::size).sum();

            logger.info("========== EXTRACTION RESULT ==========");
            logger.info("Total parsed file sections: {}", allRecords.size());
            logger.info("Total NodeB data: {}", totalNodeB);
            logger.info("=======================================");

            // 5. Transform
            TransformResult transformResult =
                    Transform.transformRecords(allRecords);

            // 6. Validation
            ValidationResult validationResult =
                    Validation.validateRecords(transformResult);

            int totalValid = validationResult.validRecords().size();
            totalInvalid = validationResult.invalidRecords().size();

            logger.info("========== VALIDATION RESULT ==========");
            logger.info("Total source records: {}", totalNodeB);
            logger.info("Total valid records: {}", totalValid);
            logger.info("Total invalid records: {}", totalInvalid);

            boolean reconciliationPassed =
                    totalNodeB == totalValid + totalInvalid;

            logger.info("Reconciliation check: {}", reconciliationPassed ? "PASSED" : "FAILED");

            if (!reconciliationPassed) {
                throw new IllegalStateException("Validation reconciliation failed");
            }

            // 7. Load
            Load.loadData(validationResult, executionId);

            // 8. Build validation error summary
            String validationErrorMessage = null;

            if (totalInvalid > 0) {

                validationErrorMessage = validationResult.invalidRecords()
                        .stream()
                        .map(record -> String.join("; ", record.rejectionReasons()))
                        .distinct()
                        .reduce(
                                "Validation rejected " + totalInvalid + " record(s): ",
                                (summary, reason) -> summary + reason + "; "
                        );
            }

            // 9. Complete Execution History
            ExecutionHistoryRepository.completeExecution(
                    executionId,
                    totalNodeB,
                    totalInvalid,
                    validationErrorMessage
            );

            logger.info("Execution ID {} completed successfully", executionId);

            logger.info("========== ETL APPLICATION FINISHED ==========");

        } catch (Exception e) {

            logger.error("ETL Application Failed", e);

            exitCode = 1;
            // Update execution history jika execution sudah dimulai
            if (executionId > 0) {
                try {
                    ExecutionHistoryRepository.failExecution(
                            executionId,
                            totalNodeB,
                            totalInvalid,
                            e.getMessage()
                    );

                    logger.info("Execution ID {} marked as FAILED", executionId);

                } catch (Exception historyException) {
                    logger.error("Failed to update execution history", historyException);
                }
            }

        } finally {
            DatabaseConnection.close();
        }
        System.exit(exitCode);
    }
}

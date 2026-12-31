package com.example.repository;

import com.example.config.JooqConfig;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExecutionHistoryRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(ExecutionHistoryRepository.class);

    private static final DSLContext dsl =
            JooqConfig.getDSLContext();

    private static final org.jooq.Table<?> TABLE =
            DSL.table("rai_etl_execution_history");

    // 1. Membuat catatan eksekusi baru menggunakan ID dari Redis
    public static void startExecution(String executionId) {

        if (executionId == null || executionId.isBlank()) {
            throw new IllegalArgumentException("Execution ID cannot be null or blank");
        }

        try {

            dsl.insertInto(TABLE)
                    .columns(
                            DSL.field("execution_id", SQLDataType.VARCHAR(32)),
                            DSL.field("start_time"),
                            DSL.field("execution_status"),
                            DSL.field("total_processed_records"),
                            DSL.field("total_failed_records")
                    )
                    .values(executionId, DSL.currentTimestamp(), "RUNNING", 0, 0)
                    .execute();

            logger.info("Execution history created. Execution ID: {}", executionId);

        } catch (Exception e) {

            logger.error("Failed to create execution history: {}", executionId, e);
            throw new RuntimeException("Failed to start ETL execution history", e);
        }
    }

    // 2. Memperbarui catatan jika ETL berhasil
    public static void completeExecution(
            String executionId,
            int totalProcessed,
            int totalFailed,
            String errorMessage
    ) {

        if (executionId == null || executionId.isBlank()) {
            throw new IllegalArgumentException("Execution ID cannot be null or blank");
        }

        try {

            int updatedRows = dsl
                    .update(TABLE)
                    .set(DSL.field("end_time"), DSL.currentTimestamp())
                    .set(DSL.field("execution_status"), "SUCCESS")
                    .set(DSL.field("total_processed_records"), totalProcessed)
                    .set(DSL.field("total_failed_records"), totalFailed)
                    .set(DSL.field("error_message"), errorMessage)
                    .where(
                            DSL.field("execution_id", SQLDataType.VARCHAR(32))
                                    .eq(executionId)
                    )
                    .execute();

            if (updatedRows == 0) {
                throw new IllegalStateException("Execution history not found: " + executionId);
            }

            logger.info("Execution {} completed successfully", executionId);

        } catch (Exception e) {

            logger.error("Failed to update successful execution history: {}", executionId, e);
            throw new RuntimeException("Failed to complete execution history", e);
        }
    }

    // 3. Memperbarui catatan jika ETL gagal
    public static void failExecution(
            String executionId,
            int totalProcessed,
            int totalFailed,
            String errorMessage
    ) {

        if (executionId == null || executionId.isBlank()) {
            throw new IllegalArgumentException("Execution ID cannot be null or blank");
        }

        try {

            int updatedRows = dsl
                    .update(TABLE)
                    .set(DSL.field("end_time"), DSL.currentTimestamp())
                    .set(DSL.field("execution_status"), "FAILED")
                    .set(DSL.field("total_processed_records"), totalProcessed)
                    .set(DSL.field("total_failed_records"), totalFailed)
                    .set(DSL.field("error_message"), errorMessage)
                    .where(
                            DSL.field("execution_id", SQLDataType.VARCHAR(32))
                                    .eq(executionId)
                    )
                    .execute();

            if (updatedRows == 0) {
                throw new IllegalStateException("Execution history not found: " + executionId);
            }

            logger.info("Execution {} marked as FAILED", executionId);

        } catch (Exception e) {

            logger.error("Failed to update failed execution history: {}", executionId, e);
            throw new RuntimeException("Failed to record execution failure", e);
        }
    }
}
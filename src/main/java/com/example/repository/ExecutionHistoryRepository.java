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

    // 1. Membuat catatan eksekusi baru
    public static long startExecution() {

        try {

            Long executionId = dsl.<Long>transactionResult(configuration -> {

                DSLContext tx = DSL.using(configuration);

                // Insert execution history
                tx.insertInto(TABLE)
                        .columns(
                                DSL.field("start_time"),
                                DSL.field("execution_status"),
                                DSL.field("total_processed_records"),
                                DSL.field("total_failed_records"))
                        .values(DSL.currentTimestamp(), "RUNNING", 0, 0)
                        .execute();

                // Mengambil generated ID pada koneksi transaksi yang sama
                Object result = tx.fetchValue("SELECT LAST_INSERT_ID()");
                return ((Number) result).longValue();
            });

            if (executionId == null || executionId <= 0) {
                throw new IllegalStateException("Failed to retrieve execution ID");
            }

            logger.info("Execution history created. Execution ID: {}", executionId);
            return executionId;

        } catch (Exception e) {

            logger.error("Failed to create execution history", e);
            throw new RuntimeException("Failed to start ETL execution history", e);
        }
    }

    // 2. Memperbarui catatan jika ETL berhasil
    public static void completeExecution(
            long executionId,
            int totalProcessed,
            int totalFailed
    ) {

        try {

            int updatedRows = dsl
                    .update(TABLE)
                    .set(DSL.field("end_time"), DSL.currentTimestamp())
                    .set(DSL.field("execution_status"), "SUCCESS")
                    .set(DSL.field("total_processed_records"), totalProcessed)
                    .set(DSL.field("total_failed_records"), totalFailed)
                    .set(DSL.field("error_message"), (String) null)
                    .where(DSL.field("execution_id", SQLDataType.BIGINT).eq(executionId)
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
            long executionId,
            int totalProcessed,
            int totalFailed,
            String errorMessage
    ) {

        try {

            int updatedRows = dsl
                    .update(TABLE)
                    .set(DSL.field("end_time"), DSL.currentTimestamp())
                    .set(DSL.field("execution_status"), "FAILED")
                    .set(DSL.field("total_processed_records"), totalProcessed)
                    .set(DSL.field("total_failed_records"), totalFailed)
                    .set(DSL.field("error_message"), errorMessage)

                    .where(DSL.field("execution_id", SQLDataType.BIGINT).eq(executionId)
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
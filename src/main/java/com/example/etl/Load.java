package com.example.etl;

import com.example.config.JooqConfig;
import com.example.model.ValidationResult;
import com.example.repository.NodeBRepository;
import com.example.repository.InvalidNodeBRepository;
import com.example.repository.NodeBHistoryRepository;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Load {

    private static final Logger logger =
            LoggerFactory.getLogger(Load.class);

    // Mengatur seluruh proses Load dalam satu transaksi
    public static int loadData(
            ValidationResult validationResult,
            long executionId
    ) {

        if (validationResult == null) {
            throw new IllegalArgumentException("Validation result cannot be null");
        }

        logger.info("========== LOAD STARTED ==========");
        logger.info("Execution ID: {}", executionId);

        int totalValid = validationResult.validRecords().size();
        int totalInvalid = validationResult.invalidRecords().size();
        int totalSource = totalValid + totalInvalid;

        NodeBRepository.BatchResult[] batchResult = {
                new NodeBRepository.BatchResult(0, 0, 0, List.of())
        };

        int[] savedInvalid = {0};

        try {

            logger.info("Total source records: {}", totalSource);

            DSLContext dsl = JooqConfig.getDSLContext();

            // 1. Menjalankan seluruh operasi dalam satu transaksi
            try {

                dsl.transaction(configuration -> {

                    DSLContext tx = DSL.using(configuration);

                    logger.info("Database transaction started");

                    // 1. Memproses data valid ke tabel utama
                    batchResult[0] = NodeBRepository.processBatch(tx, validationResult.validRecords());

                    // 2. Menyimpan data invalid
                    savedInvalid[0] = InvalidNodeBRepository.insertBatch(tx, validationResult.invalidRecords());

                    // 3. Menyimpan history data valid
                    NodeBHistoryRepository.insertValidHistory(tx, executionId, batchResult[0]);

                    // 4. Menyimpan history data invalid
                    NodeBHistoryRepository.insertInvalidHistory(tx, executionId, validationResult.invalidRecords());

                    logger.info("All loading operations completed");

                });

            } catch (Exception e) {

                logger.error("LOAD TRANSACTION FAILED. Rollback was triggered.", e);
                throw new RuntimeException("Failed during database transaction", e);
            }

            // 2. Transaksi sudah berhasil COMMIT
            logger.info("Database transaction committed");

            // 3. Menghitung hasil operasi
            int inserted = batchResult[0].inserted();
            int updated = batchResult[0].updated();
            int skipped = batchResult[0].skipped();
            int rejected = savedInvalid[0];

            int totalHandled = inserted + updated + skipped + rejected;

            // 4. Mengambil jumlah data setelah commit
            try {

                int totalDatabase = NodeBRepository.countAll();

                showLoadSummary(
                        totalSource,
                        inserted,
                        updated,
                        skipped,
                        rejected,
                        totalHandled,
                        totalDatabase
                );

                logger.info("========== LOAD FINISHED ==========");
                return totalHandled;

            } catch (Exception e) {

                logger.error("POST-COMMIT PROCESS FAILED. Database transaction was already committed.", e);
                throw new RuntimeException("Load committed, but post-commit processing failed", e);
            }

        } catch (Exception e) {

            // Menangani kegagalan mendapatkan DSLContext atau kegagalan lainnya
            // yang tidak ditangani oleh blok internal.
            throw new RuntimeException("Failed to load ETL data", e);
        }
    }

    // Menampilkan ringkasan hasil Load
    public static void showLoadSummary(
            int totalSource,
            int inserted,
            int updated,
            int skipped,
            int rejected,
            int totalHandled,
            int totalDatabase
    ) {

        logger.info("========== ETL EXECUTION SUMMARY ==========");
        logger.info("Total source records       : {}", totalSource);
        logger.info("Total inserted records     : {}", inserted);
        logger.info("Total updated records      : {}", updated);
        logger.info("Total skipped records      : {}", skipped);
        logger.info("Total rejected records     : {}", rejected);
        logger.info("-------------------------------------------");
        logger.info("Total records handled      : {}", totalHandled);
        logger.info("Total records in database  : {}", totalDatabase);
        logger.info("===========================================");
    }
}

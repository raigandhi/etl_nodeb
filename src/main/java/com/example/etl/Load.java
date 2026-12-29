package com.example.etl;

import com.example.config.JooqConfig;
import com.example.model.ValidationResult;
import com.example.repository.NodeBRepository;
import com.example.repository.InvalidNodeBRepository;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Load {

    private static final Logger logger =
            LoggerFactory.getLogger(Load.class);

    // Mengatur seluruh proses Load dalam satu transaksi
    public static int loadData(ValidationResult validationResult) {

        if (validationResult == null) {
            throw new IllegalArgumentException("Validation result cannot be null");
        }

        logger.info("========== LOAD STARTED ==========");

        int totalValid = validationResult.validRecords().size();
        int totalInvalid = validationResult.invalidRecords().size();
        int totalSource = totalValid + totalInvalid;

        // Menyiapkan tempat untuk menyimpan hasil proses
        NodeBRepository.BatchResult[] batchResult = {
                new NodeBRepository.BatchResult(0, 0, 0)
        };

        int[] savedInvalid = {0};

        DSLContext dsl = JooqConfig.getDSLContext();

        try {

            logger.info("Total source records: {}", totalSource);

            // Membuka satu transaksi untuk seluruh proses Load
            dsl.transaction(configuration -> {

                DSLContext tx = DSL.using(configuration);

                logger.info("Database transaction started");

                // 1. Memproses data valid
                batchResult[0] = NodeBRepository.processBatch(tx, validationResult.validRecords());

                // 2. Menyimpan data invalid
                savedInvalid[0] = InvalidNodeBRepository.insertBatch(tx, validationResult.invalidRecords());

                logger.info("All loading operations completed");
            });

            // Sampai di sini transaksi sudah berhasil COMMIT

            logger.info("Database transaction committed");

            int inserted = batchResult[0].inserted();
            int updated = batchResult[0].updated();
            int skipped = batchResult[0].skipped();
            int rejected = savedInvalid[0];

            int totalHandled = inserted + updated + skipped + rejected;

            // Menghitung jumlah data utama setelah transaksi berhasil
            int totalDatabase = NodeBRepository.countAll();

            // Menampilkan ringkasan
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

            // Jika terjadi kegagalan, transaksi akan di-ROLLBACK oleh jOOQ
            logger.error("LOAD PROCESS FAILED. Database transaction rolled back.", e);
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
        logger.info("Total inserted records    : {}", inserted);
        logger.info("Total updated records     : {}", updated);
        logger.info("Total skipped records     : {}", skipped);
        logger.info("Total rejected records    : {}", rejected);
        logger.info("-------------------------------------------");
        logger.info("Total records handled     : {}", totalHandled);
        logger.info("Total records in database : {}", totalDatabase);
        logger.info("===========================================");
    }
}

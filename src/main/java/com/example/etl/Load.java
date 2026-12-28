package com.example.etl;

import com.example.model.ValidationResult;
import com.example.repository.NodeBRepository;
import com.example.repository.InvalidNodeBRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Load {

    private static final Logger logger =
            LoggerFactory.getLogger(Load.class);

    // 1. Load data valid ke tabel utama
    public static int loadValidData(ValidationResult validationResult) {

        logger.info("========== LOAD VALID DATA ==========");

        int totalValid = validationResult.validRecords().size();

        if (totalValid == 0) {
            logger.warn("No valid data available to load");
            return 0;
        }

        logger.info("Total valid data to load: {}", totalValid);

        int processedRows = NodeBRepository.upsertBatch(validationResult.validRecords());

        logger.info("Total valid records processed: {}", processedRows);

        return processedRows;
    }

    // 2. Load data invalid ke tabel penampungan
    public static int loadInvalidData(ValidationResult validationResult) {

        logger.info("========== LOAD INVALID DATA ==========");

        int totalInvalid = validationResult.invalidRecords().size();

        if (totalInvalid == 0) {
            logger.info("No invalid data to save");
            return 0;
        }

        logger.info("Total invalid data to save: {}", totalInvalid);

        int savedRows = InvalidNodeBRepository.insertBatch(validationResult.invalidRecords());

        logger.info("Total invalid records saved: {}", savedRows);

        return savedRows;
    }

    // 3. Menampilkan ringkasan proses Load
    public static void showLoadSummary(
            int totalValid,
            int totalInvalid,
            int processedValid,
            int savedInvalid
    ) {

        logger.info("========== LOAD SUMMARY ==========");
        logger.info("Total valid records: {}", totalValid);
        logger.info("Total invalid records: {}", totalInvalid);
        logger.info("Valid records processed: {}", processedValid);
        logger.info("Invalid records saved: {}", savedInvalid);
        logger.info("Total records handled: {}", processedValid + savedInvalid);
        logger.info("==================================");
    }

    // 4. Mengatur seluruh proses Load
    public static int loadData(ValidationResult validationResult) {

        if (validationResult == null) {
            throw new IllegalArgumentException(
                    "Validation result cannot be null"
            );
        }

        logger.info("========== LOAD STARTED ==========");

        try {

            int totalValid = validationResult.validRecords().size();
            int totalInvalid = validationResult.invalidRecords().size();

            int processedValid = loadValidData(validationResult);

            int savedInvalid = loadInvalidData(validationResult);

            showLoadSummary(
                    totalValid,
                    totalInvalid,
                    processedValid,
                    savedInvalid
            );

            logger.info("========== LOAD FINISHED ==========");

            return processedValid;

        } catch (Exception e) {

            logger.error("LOAD PROCESS FAILED", e);

            throw new RuntimeException("Failed to load ETL data", e);
        }
    }
}

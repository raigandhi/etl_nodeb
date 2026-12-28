package com.example;

import com.example.database.CreateTable;
import com.example.config.DatabaseConnection;

import com.example.etl.Extract;
import com.example.etl.Transform;
import com.example.etl.Validation;
import com.example.etl.Load;

import com.example.model.RawData;
import com.example.model.NodeBData;
import com.example.model.ValidationResult;

import com.example.repository.NodeBRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        try {
            logger.info("========== ETL APPLICATION STARTED ==========");

            // 1. Create Table
            CreateTable.createTable();

            // 2. Extract
            List<String> records = Extract.extractRecords("input/DTE - Technical Test.txt");

            // 3. Parse Records
            List<List<RawData>> allRecords = Extract.parseRecords(records);

            int totalNodeB = allRecords.stream().mapToInt(List::size).sum();

            logger.info("========== EXTRACTION RESULT ==========");
            logger.info("Total file records: {}", allRecords.size());
            logger.info("Total NodeB data: {}", totalNodeB);
            logger.info("=======================================");

            // 4. Transform
            List<List<NodeBData>> transformedRecords = Transform.transformRecords(allRecords);

            // 5. Validation
            ValidationResult validationResult = Validation.validateRecords(transformedRecords);

            int totalValid = validationResult.validRecords().size();

            int totalInvalid = validationResult.invalidRecords().size();

            logger.info("========== VALIDATION RESULT ==========");
            logger.info("Total source records: {}", totalNodeB);
            logger.info("Total valid records: {}", totalValid);
            logger.info("Total invalid records: {}", totalInvalid);

            boolean reconciliationPassed = totalNodeB == totalValid + totalInvalid;

            logger.info("Reconciliation check: {}", reconciliationPassed ? "PASSED" : "FAILED");

            if (!reconciliationPassed) {
                throw new IllegalStateException(
                        "Validation reconciliation failed"
                );
            }

            // 6. Load
            int totalProcessed = Load.loadData(validationResult);

            logger.info("Total valid records processed: {}", totalProcessed);

            // 7. Count current database records
            NodeBRepository.countAll();

            logger.info("========== ETL APPLICATION FINISHED ==========");

        } catch (Exception e) {
            logger.error("ETL Application Failed", e);

        } finally {

            DatabaseConnection.close();

        }
    }
}

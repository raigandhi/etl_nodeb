
package com.example.etl;

import com.example.model.NodeBData;
import com.example.model.TransformedNodeB;
import com.example.model.InvalidNodeBData;
import com.example.model.ValidationResult;
import com.example.model.TransformResult;
import com.example.model.RejectionStage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Validation {

    private static final Logger logger =
            LoggerFactory.getLogger(Validation.class);

    private record ValidationEntry(
            TransformedNodeB transformedNodeB,
            List<String> reasons
    ) {}

    public static ValidationResult validateRecords(TransformResult transformResult) {

        List<TransformedNodeB> validRecords = new ArrayList<>();

        // Menampung invalid dari Transform dan Validation
        List<InvalidNodeBData> invalidRecords = new ArrayList<>(transformResult.invalidRecords());

        List<ValidationEntry> entries = new ArrayList<>();

        Map<Long, List<ValidationEntry>> nodeBIdGroups = new LinkedHashMap<>();

        int totalNodeB = transformResult.invalidRecords().size();

        logger.info("========== VALIDATION STARTED ==========");

        // TAHAP 1: Validasi atribut
        List<List<TransformedNodeB>> allRecords =
                transformResult.transformedRecords();

        for (int i = 0; i < allRecords.size(); i++) {

            List<TransformedNodeB> nodeBList = allRecords.get(i);

            for (int j = 0; j < nodeBList.size(); j++) {

                TransformedNodeB transformed = nodeBList.get(j);
                NodeBData data = transformed.data();

                totalNodeB++;

                List<String> reasons = new ArrayList<>();

                // 1. Validasi NodeB Name
                validateString(data.nodebName(), "NodeB Name", reasons);

                // 2. Validasi NodeB ID
                if (data.nodebIdRaw() == null
                        || data.nodebIdRaw().isBlank()) {
                    reasons.add("NodeB ID is null or empty");

                } else if (data.nodebId() == null) {
                    reasons.add("NodeB ID is not a valid number: " + data.nodebIdRaw());
                }

                // 3. Validasi Administrative State
                validateString(data.administrativeState(), "Administrative state", reasons
                );

                // 4. Validasi atribut wajib
                validateString(data.subrackName(), "Subrack name", reasons);
                validateString(data.iubTransBearerType(), "IUB Trans Bearer Type", reasons);
                validateString(data.nodebProtocolVersion(), "NodeB Protocol Version", reasons);
                validateString(data.resourceManagementMode(), "Resource Management Mode", reasons);
                validateString(data.nodebHostType(), "NodeB Host Type", reasons);
                validateString(data.sharingTypeOfNodeb(), "Sharing Type Of NodeB", reasons);

                // 5. Validasi TINYINT
                validateTinyInt(data.subrackNo(), "Subrack No.", reasons);
                validateTinyInt(data.slotNo(), "Slot No.", reasons);
                validateTinyInt(data.subsystemNo(), "Subsystem No.", reasons);
                validateTinyInt(data.iubTransDelay(), "IUB Trans Delay", reasons);
                validateTinyInt(data.cnOperatorIndex(), "Cn Operator Index", reasons);

                // 6. Validasi boolean wajib
                validateRequired(data.satelliteTransInd(), "Satellite Trans Ind", reasons);
                validateRequired(data.nodebTraceSwitch(), "NodeB Trace Switch", reasons);
                validateRequired(data.dssNodebFlag(), "DSS NodeB Flag", reasons);

                ValidationEntry entry = new ValidationEntry(transformed, reasons);

                entries.add(entry);

                if (data.nodebId() != null) {
                    nodeBIdGroups.computeIfAbsent(data.nodebId(), key -> new ArrayList<>()).add(entry);
                }
            }
        }

        // TAHAP 2: Pemeriksaan duplikat
        logger.info("========== DUPLICATE CHECK ==========");

        for (Map.Entry<Long, List<ValidationEntry>> group
                : nodeBIdGroups.entrySet()) {

            Long nodeBId = group.getKey();
            List<ValidationEntry> duplicates = group.getValue();

            if (duplicates.size() <= 1) {
                continue;
            }

            NodeBData firstData = duplicates.get(0).transformedNodeB().data();

            boolean identical = true;

            for (int i = 1; i < duplicates.size(); i++) {

                NodeBData currentData = duplicates.get(i).transformedNodeB().data();

                if (!firstData.equals(currentData)) {
                    identical = false;
                    break;
                }
            }

            if (identical) {
                logger.info("NodeB ID {} found {} identical records", nodeBId, duplicates.size());

                for (int i = 1; i < duplicates.size(); i++) {
                    duplicates.get(i).reasons().add("Duplicate identical NodeB ID: " + nodeBId);
                }

            } else {
                logger.warn("NodeB ID {} has conflicting records: {} records", nodeBId, duplicates.size());

                for (ValidationEntry entry : duplicates) {
                    entry.reasons().add("Conflicting data detected for NodeB ID: " + nodeBId);
                }
            }
        }

        // TAHAP 3: Memisahkan valid dan invalid
        logger.info("========== VALIDATION RESULT ==========");

        for (ValidationEntry entry : entries) {

            TransformedNodeB transformed = entry.transformedNodeB();

            if (entry.reasons().isEmpty()) {
                validRecords.add(transformed);
//                logger.info("{}: VALID", transformed.sourceLocation());
                logger.debug("{}: VALID", transformed.sourceLocation());

            } else {
                invalidRecords.add(new InvalidNodeBData(
                        transformed.rawData(),
                        transformed.data(),
                        transformed.sourceLocation(),
                        RejectionStage.VALIDATION,
                        entry.reasons()
                ));

                logger.warn("{}: INVALID - {}", transformed.sourceLocation(), String.join("; ", entry.reasons()));
            }
        }

        logger.info("========== VALIDATION SUMMARY ==========");
        logger.info("Total source records: {}", totalNodeB);
        logger.info("Total valid records: {}", validRecords.size());
        logger.info("Total invalid records: {}", invalidRecords.size());

        boolean reconciliationPassed = totalNodeB == validRecords.size() + invalidRecords.size();

        logger.info("Reconciliation check: {}", reconciliationPassed ? "PASSED" : "FAILED");
        logger.info("========================================");

        if (!reconciliationPassed) {
            throw new IllegalStateException("Validation reconciliation failed");
        }

        return new ValidationResult(validRecords, invalidRecords);
    }

    private static void validateString(
            String value,
            String columnName,
            List<String> reasons) {

        if (value == null || value.isBlank()) {
            reasons.add(columnName + " is empty or null");
        }
    }

    private static void validateRequired(
            Object value,
            String columnName,
            List<String> reasons) {

        if (value == null) {
            reasons.add(columnName + " is null");
        }
    }

    private static void validateTinyInt(
            Integer value,
            String columnName,
            List<String> reasons) {

        if (value == null) {
            reasons.add(columnName + " is null");

        } else if (value < -128 || value > 127) {
            reasons.add(columnName + " value " + value + " is outside TINYINT range");
        }
    }
}

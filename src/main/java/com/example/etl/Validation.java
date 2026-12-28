package com.example.etl;

import com.example.model.NodeBData;
import com.example.model.InvalidNodeBData;
import com.example.model.ValidationResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Validation {

    private static final Logger logger =
            LoggerFactory.getLogger(Validation.class);

    // Menyimpan data beserta lokasi dan alasan invalid
    private record ValidationEntry(
            NodeBData data,
            String location,
            List<String> reasons
    ) {}

    public static ValidationResult validateRecords(
            List<List<NodeBData>> allRecords) {

        List<NodeBData> validRecords = new ArrayList<>();
        List<InvalidNodeBData> invalidRecords = new ArrayList<>();
        List<ValidationEntry> entries = new ArrayList<>();

        // Mengelompokkan data berdasarkan NodeB ID
        Map<Long, List<ValidationEntry>> nodeBIdGroups = new LinkedHashMap<>();

        int totalNodeB = 0;

        logger.info("========== VALIDATION STARTED ==========");

        // TAHAP 1: Validasi atribut masing-masing data
        for (int i = 0; i < allRecords.size(); i++) {

            List<NodeBData> nodeBList = allRecords.get(i);

            for (int j = 0; j < nodeBList.size(); j++) {

                NodeBData data = nodeBList.get(j);
                totalNodeB++;

                String location = "Record " + (i + 1) + ", NodeB " + (j + 1);

                List<String> reasons = new ArrayList<>();

                if (data == null) {
                    reasons.add("NodeB data is null");

                } else {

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
                    validateString(data.administrativeState(), "Administrative state", reasons);

                    // 4. Validasi atribut wajib lainnya
                    validateString(data.subrackName(), "Subrack name", reasons);
                    validateString(data.iubTransBearerType(), "IUB Trans Bearer Type", reasons);
                    validateString(data.nodebProtocolVersion(), "NodeB Protocol Version", reasons);
                    validateString(data.resourceManagementMode(), "Resource Management Mode", reasons);
                    validateString(data.nodebHostType(), "NodeB Host Type", reasons);
                    validateString(data.sharingTypeOfNodeb(), "Sharing Type Of NodeB", reasons);
                    validateTinyInt(data.subrackNo(), "Subrack No.", reasons);
                    validateTinyInt(data.slotNo(), "Slot No.", reasons);
                    validateTinyInt(data.subsystemNo(), "Subsystem No.", reasons);
                    validateTinyInt(data.iubTransDelay(), "IUB Trans Delay", reasons);
                    validateTinyInt(data.cnOperatorIndex(), "Cn Operator Index", reasons);
                    validateRequired(data.satelliteTransInd(), "Satellite Trans Ind", reasons);
                    validateRequired(data.nodebTraceSwitch(), "NodeB Trace Switch", reasons);
                    validateRequired(data.dssNodebFlag(), "DSS NodeB Flag", reasons);
                }

                ValidationEntry entry = new ValidationEntry(data, location, reasons);

                entries.add(entry);

                // Hanya NodeB ID numerik yang bisa dikelompokkan
                if (data != null && data.nodebId() != null) {
                    nodeBIdGroups.computeIfAbsent(data.nodebId(), key -> new ArrayList<>()).add(entry);
                }
            }
        }

        // TAHAP 2: Pemeriksaan duplikat NodeB ID
        logger.info("========== DUPLICATE CHECK ==========");

        for (Map.Entry<Long, List<ValidationEntry>> group
                : nodeBIdGroups.entrySet()) {

            Long nodeBId = group.getKey();
            List<ValidationEntry> duplicates = group.getValue();

            if (duplicates.size() <= 1) {
                continue;
            }

            // Bandingkan seluruh atribut dengan data pertama
            NodeBData firstData = duplicates.get(0).data();

            boolean identical = true;

            for (int i = 1; i < duplicates.size(); i++) {

                if (!firstData.equals(duplicates.get(i).data())) {
                    identical = false;
                    break;
                }
            }

            if (identical) {
                logger.info("NodeB ID {} found {} identical records", nodeBId, duplicates.size());

                // Data pertama dipertahankan.
                // Data berikutnya ditandai sebagai duplikat identik.
                for (int i = 1; i < duplicates.size(); i++) {

                    duplicates.get(i).reasons().add("Duplicate identical NodeB ID: " + nodeBId);
                }

            } else {
                logger.warn("NodeB ID {} has conflicting records: {} records", nodeBId, duplicates.size());

                // Semua data dengan ID ini ditandai konflik
                for (ValidationEntry entry : duplicates) {

                    entry.reasons().add("Conflicting data detected for NodeB ID: " + nodeBId);
                }
            }
        }

        // TAHAP 3: Memisahkan data valid dan invalid
        logger.info("========== VALIDATION RESULT ==========");

        for (ValidationEntry entry : entries) {

            if (entry.reasons().isEmpty()) {
                validRecords.add(entry.data());
                logger.info("{}: VALID", entry.location());

            } else {
                invalidRecords.add(new InvalidNodeBData(entry.data(), entry.reasons()));
                logger.warn("{}: INVALID - {}", entry.location(), String.join("; ", entry.reasons()));
            }
        }

        logger.info("========== VALIDATION SUMMARY ==========");
        logger.info("Total source records: {}", totalNodeB);
        logger.info("Total valid records: {}", validRecords.size());
        logger.info("Total invalid records: {}", invalidRecords.size());
        logger.info("Reconciliation check: {}", totalNodeB == validRecords.size() + invalidRecords.size() ? "PASSED" : "FAILED");
        logger.info("========================================");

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
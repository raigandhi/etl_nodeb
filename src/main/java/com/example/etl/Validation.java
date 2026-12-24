package com.example.etl;

import com.example.model.NodeBData;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Validation {

    private static final Logger logger =
            LoggerFactory.getLogger(Validation.class);

    public static boolean validateRecords(
            List<List<NodeBData>> allRecords) {

        int totalNodeB = 0;
        int totalErrors = 0;

        logger.info("========== VALIDATION STARTED ==========");

        for (int i = 0; i < allRecords.size(); i++) {

            List<NodeBData> nodeBList = allRecords.get(i);
            int recordErrors = 0;

            for (int j = 0; j < nodeBList.size(); j++) {

                NodeBData data = nodeBList.get(j);
                totalNodeB++;

                String location =
                        "Record " + (i + 1) + ", NodeB " + (j + 1);

                if (data == null) {
                    logger.error("{}: NodeB data is null", location);
                    recordErrors++;
                    continue;
                }

                // Validasi atribut wajib bertipe String
                recordErrors += validateString(
                        data.nodebName(), "NodeB Name", location);

                recordErrors += validateString(
                        data.subrackName(), "Subrack name", location);

                recordErrors += validateString(
                        data.iubTransBearerType(),
                        "IUB Trans Bearer Type", location);

                recordErrors += validateString(
                        data.nodebProtocolVersion(),
                        "NodeB Protocol Version", location);

                recordErrors += validateString(
                        data.resourceManagementMode(),
                        "Resource Management Mode", location);

                recordErrors += validateString(
                        data.nodebHostType(),
                        "NodeB Host Type", location);

                recordErrors += validateString(
                        data.sharingTypeOfNodeb(),
                        "Sharing Type Of NodeB", location);

                recordErrors += validateString(
                        data.administrativeState(),
                        "Administrative state", location);

                // Validasi atribut wajib bertipe Long
                recordErrors += validateRequired(
                        data.nodebId(), "NodeB ID", location);

                // Validasi atribut wajib bertipe Integer
                recordErrors += validateTinyInt(
                        data.subrackNo(), "Subrack No.", location);

                recordErrors += validateTinyInt(
                        data.slotNo(), "Slot No.", location);

                recordErrors += validateTinyInt(
                        data.subsystemNo(), "Subsystem No.", location);

                recordErrors += validateTinyInt(
                        data.iubTransDelay(), "IUB Trans Delay", location);

                recordErrors += validateTinyInt(
                        data.cnOperatorIndex(), "Cn Operator Index", location);

                // Validasi atribut wajib bertipe Boolean
                recordErrors += validateRequired(
                        data.satelliteTransInd(),
                        "Satellite Trans Ind", location);

                recordErrors += validateRequired(
                        data.nodebTraceSwitch(),
                        "NodeB Trace Switch", location);

                recordErrors += validateRequired(
                        data.dssNodebFlag(),
                        "DSS NodeB Flag", location);

                // IP Trans Apart Ind, Peer RNC ID,
                // dan Peer NodeB ID memang boleh null.

            }

            totalErrors += recordErrors;

            logger.info(
                    "Record {} validation: {} NodeB, {} errors",
                    i + 1,
                    nodeBList.size(),
                    recordErrors
            );
        }

        logger.info("========== VALIDATION SUMMARY ==========");
        logger.info("Total NodeB checked: {}", totalNodeB);
        logger.info("Total validation errors: {}", totalErrors);

        if (totalErrors == 0) {
            logger.info("Validation result: ALL DATA VALID");
        } else {
            logger.error("Validation result: DATA INVALID");
        }

        logger.info("========================================");

        return totalErrors == 0;
    }

    private static int validateString(
            String value,
            String columnName,
            String location) {

        if (value == null || value.isBlank()) {
            logger.error(
                    "{}: {} is empty or null",
                    location,
                    columnName
            );
            return 1;
        }

        return 0;
    }

    private static int validateRequired(
            Object value,
            String columnName,
            String location) {

        if (value == null) {
            logger.error(
                    "{}: {} is null",
                    location,
                    columnName
            );
            return 1;
        }

        return 0;
    }

    private static int validateTinyInt(
            Integer value,
            String columnName,
            String location) {

        if (value == null) {
            logger.error(
                    "{}: {} is null",
                    location,
                    columnName
            );
            return 1;
        }

        if (value < -128 || value > 127) {
            logger.error(
                    "{}: {} value {} is outside TINYINT range",
                    location,
                    columnName,
                    value
            );
            return 1;
        }

        return 0;
    }
}

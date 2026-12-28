package com.example.etl;

import com.example.model.RawData;
import com.example.model.NodeBData;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class Transform {

    private static final Logger logger =
            LoggerFactory.getLogger(Transform.class);

    public static List<List<NodeBData>> transformRecords(
            List<List<RawData>> allRecords) {

        List<List<NodeBData>> transformedRecords = new ArrayList<>();

        logger.info("========== TRANSFORM STARTED ==========");

        for (int i = 0; i < allRecords.size(); i++) {

            List<NodeBData> nodeBList = new ArrayList<>();

            List<RawData> rawNodeBList = allRecords.get(i);

            for (int j = 0; j < rawNodeBList.size(); j++) {

                RawData rawData = rawNodeBList.get(j);

                try {
                    // Simpan nilai asli NodeB ID
                    String nodebIdRaw = getString(rawData, "NodeB ID");

                    // Konversi NodeB ID tanpa menghentikan ETL
                    Long nodebId = parseNodeBId(nodebIdRaw, i + 1, j + 1);

                    NodeBData nodeBData = new NodeBData(

                            getString(rawData, "NodeB Name"), nodebId,
                            getInteger(rawData, "Subrack No."),
                            getString(rawData, "Subrack name"),
                            getInteger(rawData, "Slot No."),
                            getInteger(rawData, "Subsystem No."),
                            getString(rawData, "IUB Trans Bearer Type"),
                            getString(rawData, "IP Trans Apart Ind"),
                            getInteger(rawData, "IUB Trans Delay"),
                            getBoolean(rawData, "Satellite Trans Ind"),
                            getString(rawData, "NodeB Protocol Version"),
                            getString(rawData, "Resource Management Mode"),
                            getBoolean(rawData, "NodeB Trace Switch"),
                            getString(rawData, "NodeB Host Type"),
                            getLong(rawData, "Peer RNC ID"),
                            getLong(rawData, "Peer NodeB ID"),
                            getString(rawData, "Sharing Type Of NodeB"),
                            getInteger(rawData, "Cn Operator Index"),
                            getBoolean(rawData, "DSS NodeB Flag"),
                            getString(rawData, "Administrative state"),

                            // Nilai asli NodeB ID
                            nodebIdRaw
                    );

                    nodeBList.add(nodeBData);

                } catch (Exception e) {

                    logger.error("Transform failed at Record {}, NodeB {}", i + 1, j + 1, e);

                    throw new RuntimeException("Transform failed for Record " + (i + 1) + ", NodeB " + (j + 1), e);
                }
            }

            transformedRecords.add(nodeBList);

            logger.info("Record {} transformed: {} NodeB data", i + 1, nodeBList.size());
        }

        int totalNodeB = transformedRecords.stream().mapToInt(List::size).sum();

        logger.info("========== TRANSFORM SUMMARY ==========");
        logger.info("Total records: {}", transformedRecords.size());
        logger.info("Total transformed NodeB: {}", totalNodeB);
        logger.info("=======================================");

        return transformedRecords;
    }

    private static Long parseNodeBId(
            String value,
            int recordNumber,
            int nodeBNumber) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Long.parseLong(value.trim());

        } catch (NumberFormatException e) {

            logger.warn("Record {}, NodeB {}: NodeB ID '{}' is not a valid number", recordNumber, nodeBNumber, value);

            return null;
        }
    }

    private static String getString(
            RawData data, String columnName) {

        String value = data.getAttribute(columnName);

        if (value == null || value.trim().equalsIgnoreCase("<NULL>")) {
            return null;
        }

        return value.trim();
    }

    private static Long getLong(
            RawData data, String columnName) {

        String value = getString(data, columnName);

        if (value == null) {
            return null;
        }

        return Long.parseLong(value);
    }

    private static Integer getInteger(
            RawData data, String columnName) {

        String value = getString(data, columnName);

        if (value == null) {
            return null;
        }

        return Integer.parseInt(value);
    }

    private static Boolean getBoolean(
            RawData data, String columnName) {

        String value = getString(data, columnName);

        if (value == null) {
            return null;
        }

        return switch (value.trim().toUpperCase()) {
            case "TRUE", "ON" -> true;
            case "FALSE", "OFF" -> false;
            default -> throw new IllegalArgumentException("Invalid boolean value for " + columnName + ": " + value);
        };
    }
}

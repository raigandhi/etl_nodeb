
package com.example.etl;

import com.example.model.RawData;
import com.example.model.NodeBData;
import com.example.model.TransformedNodeB;
import com.example.model.InvalidNodeBData;
import com.example.model.RejectionStage;
import com.example.model.TransformResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Transform {

    private static final Logger logger =
            LoggerFactory.getLogger(Transform.class);

    public static TransformResult transformRecords(
            List<List<RawData>> allRecords) {

        List<List<TransformedNodeB>> transformedRecords = new ArrayList<>();
        List<InvalidNodeBData> invalidRecords = new ArrayList<>();

        logger.info("========== TRANSFORM STARTED ==========");

        for (int i = 0; i < allRecords.size(); i++) {

            List<TransformedNodeB> nodeBList = new ArrayList<>();
            List<RawData> rawNodeBList = allRecords.get(i);
            int failedCount = 0;


            for (int j = 0; j < rawNodeBList.size(); j++) {

                RawData rawData = rawNodeBList.get(j);
                String location = "Record " + (i + 1) + ", NodeB " + (j + 1);

                List<String> reasons = new ArrayList<>();

                // Simpan atribut asli sebelum proses konversi
                Map<String, String> originalData = rawData.getAttributes();

                // Normalisasi dan konversi setiap atribut
                String nodebIdRaw = getString(rawData, "NodeB ID");
                Long nodebId = parseNodeBId(nodebIdRaw, "NodeB ID", reasons);

                NodeBData nodeBData = new NodeBData(
                        getString(rawData, "NodeB Name"),
                        nodebId,
                        getInteger(rawData, "Subrack No.", reasons),
                        getString(rawData, "Subrack name"),
                        getInteger(rawData, "Slot No.", reasons),
                        getInteger(rawData, "Subsystem No.", reasons),
                        getString(rawData, "IUB Trans Bearer Type"),
                        getString(rawData, "IP Trans Apart Ind"),
                        getInteger(rawData, "IUB Trans Delay", reasons),
                        getBoolean(rawData, "Satellite Trans Ind", reasons),
                        getString(rawData, "NodeB Protocol Version"),
                        getString(rawData, "Resource Management Mode"),
                        getBoolean(rawData, "NodeB Trace Switch", reasons),
                        getString(rawData, "NodeB Host Type"),
                        getLong(rawData, "Peer RNC ID", reasons),
                        getLong(rawData, "Peer NodeB ID", reasons),
                        getString(rawData, "Sharing Type Of NodeB"),
                        getInteger(rawData, "Cn Operator Index", reasons),
                        getBoolean(rawData, "DSS NodeB Flag", reasons),
                        getString(rawData, "Administrative state"),
                        nodebIdRaw
                );

                if (reasons.isEmpty()) {

                    nodeBList.add(new TransformedNodeB(
                            originalData,
                            nodeBData,
                            location
                    ));

//                    logger.info("{}: TRANSFORM SUCCESS", location);
                    logger.debug("{}: TRANSFORM SUCCESS", location);

                } else {

                    failedCount++;
                    invalidRecords.add(new InvalidNodeBData(
                            originalData,
                            nodeBData,
                            location,
                            RejectionStage.TRANSFORM,
                            reasons
                    ));

                    logger.warn("{}: TRANSFORM FAILED - {}", location, String.join("; ", reasons));
                }
            }

            transformedRecords.add(nodeBList);

//            logger.info("Record {} transformed: {} successful, {} failed", i + 1, nodeBList.size(), failedCount);
            logger.debug("Record {} transformed: {} successful, {} failed", i + 1, nodeBList.size(), failedCount);
        }

        int totalTransformed = transformedRecords.stream()
                .mapToInt(List::size)
                .sum();

        logger.info("========== TRANSFORM SUMMARY ==========");
        logger.info("Total successful transformations: {}", totalTransformed);
        logger.info("Total failed transformations: {}", invalidRecords.size());
        logger.info("Total source NodeB: {}", totalTransformed + invalidRecords.size());
        logger.info("=======================================");

        return new TransformResult(transformedRecords, invalidRecords);
    }

    private static String getString(RawData data, String columnName) {

        String value = data.getAttribute(columnName);

        if (value == null) {
            return null;
        }

        value = value.trim();

        // Menghapus tanda kutip hanya jika membungkus seluruh nilai
        if (value.length() >= 2
                && value.startsWith("\"")
                && value.endsWith("\"")) {

            value = value.substring(1, value.length() - 1).trim();
        }

        if (value.isEmpty() || value.equalsIgnoreCase("<NULL>")) {
            return null;
        }

        return value;
    }

    private static Long parseNodeBId(
            String value,
            String columnName,
            List<String> reasons) {

        if (value == null) {
            return null;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            reasons.add(columnName + " is not a valid number: " + value);
            return null;
        }
    }

    private static Long getLong(
            RawData data,
            String columnName,
            List<String> reasons) {

        String value = getString(data, columnName);

        if (value == null) {
            return null;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            reasons.add(columnName + " is not a valid number: " + value);
            return null;
        }
    }

    private static Integer getInteger(
            RawData data,
            String columnName,
            List<String> reasons) {

        String value = getString(data, columnName);

        if (value == null) {
            return null;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            reasons.add(columnName + " is not a valid integer: " + value);
            return null;
        }
    }

    private static Boolean getBoolean(
            RawData data,
            String columnName,
            List<String> reasons) {

        String value = getString(data, columnName);

        if (value == null) {
            return null;
        }

        return switch (value.toUpperCase()) {
            case "TRUE", "ON" -> true;
            case "FALSE", "OFF" -> false;
            default -> {
                reasons.add("Invalid boolean value for " + columnName + ": " + value);
                yield null;
            }
        };
    }
}

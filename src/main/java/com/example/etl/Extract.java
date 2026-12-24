package com.example.etl;

import com.example.model.RawData;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Extract {

    private static final Logger logger =
            LoggerFactory.getLogger(Extract.class);

    // 20 atribut NodeB yang diharapkan
    private static final Set<String> NODEB_COLUMNS = Set.of(
            "NodeB Name",
            "NodeB ID",
            "Subrack No.",
            "Subrack name",
            "Slot No.",
            "Subsystem No.",
            "IUB Trans Bearer Type",
            "IP Trans Apart Ind",
            "IUB Trans Delay",
            "Satellite Trans Ind",
            "NodeB Protocol Version",
            "Resource Management Mode",
            "NodeB Trace Switch",
            "NodeB Host Type",
            "Peer RNC ID",
            "Peer NodeB ID",
            "Sharing Type Of NodeB",
            "Cn Operator Index",
            "DSS NodeB Flag",
            "Administrative state"
    );

    public static List<String> extractRecords(String filePath) {

        List<String> records = new ArrayList<>();
        StringBuilder currentRecord = new StringBuilder();

        int totalLines = 0;

        try (BufferedReader reader =
                     Files.newBufferedReader(Path.of(filePath))) {

            String line;

            while ((line = reader.readLine()) != null) {

                totalLines++;

                // Mendeteksi awal record
                if (line.startsWith("+++")) {

                    if (!currentRecord.isEmpty()) {
                        records.add(currentRecord.toString());
                    }

                    currentRecord.setLength(0);
                }

                if (!currentRecord.isEmpty() || line.startsWith("+++")) {
                    currentRecord.append(line)
                            .append(System.lineSeparator());
                }
            }

            // Menyimpan record terakhir
            if (!currentRecord.isEmpty()) {
                records.add(currentRecord.toString());
            }

            // Ringkasan hasil extraction
            logger.info("========== EXTRACTION SUMMARY ==========");
            logger.info("Total file lines: {}", totalLines);
            logger.info("Total records: {}", records.size());
            logger.info("Expected columns per record: {}",
                    NODEB_COLUMNS.size());

            logger.info("========================================");

        } catch (IOException e) {
            logger.error("Failed to read TXT file: {}", filePath, e);
            throw new RuntimeException("Extraction failed", e);
        }

        return records;
    }


    public static List<List<RawData>> parseRecords(List<String> records) {

        List<List<RawData>> allRecords = new ArrayList<>();

        for (int i = 0; i < records.size(); i++) {

            List<RawData> nodeBList = new ArrayList<>();
            RawData currentNodeB = null;

            String[] lines = records.get(i).split("\\R");

            for (String line : lines) {

                int separator = line.indexOf("=");

                if (separator == -1) {
                    continue;
                }

                String columnName =
                        line.substring(0, separator).trim();

                String value =
                        line.substring(separator + 1).trim();

                // NodeB Name menandakan awal data NodeB baru
                if (columnName.equals("NodeB Name")) {

                    // Simpan NodeB sebelumnya
                    if (currentNodeB != null) {
                        nodeBList.add(currentNodeB);
                    }

                    // Buat objek NodeB baru
                    currentNodeB = new RawData();
                }

                // Abaikan atribut sebelum NodeB Name
                if (currentNodeB == null) {
                    continue;
                }

                if (NODEB_COLUMNS.contains(columnName)) {

                    // Menghapus tanda kutip pada nilai teks
                    if (value.startsWith("\"") && value.endsWith("\"")
                            && value.length() >= 2) {

                        value = value.substring(1, value.length() - 1);
                    }

                    currentNodeB.addAttribute(columnName, value);
                }
            }

            // Simpan NodeB terakhir
            if (currentNodeB != null) {
                nodeBList.add(currentNodeB);
            }

            allRecords.add(nodeBList);

            logger.info(
                    "Record {} contains {} NodeB data",
                    i + 1,
                    nodeBList.size()
            );

            for (int j = 0; j < nodeBList.size(); j++) {

                logger.info(
                        "Record {}, NodeB {}: {} of {} attributes",
                        i + 1,
                        j + 1,
                        nodeBList.get(j).getColumnCount(),
                        NODEB_COLUMNS.size()
                );
            }
        }

        return allRecords;
    }
}
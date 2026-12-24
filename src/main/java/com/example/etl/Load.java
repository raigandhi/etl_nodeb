package com.example.etl;

import com.example.model.NodeBData;
import com.example.repository.NodeBRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class Load {

    private static final Logger logger =
            LoggerFactory.getLogger(Load.class);

    public static int loadData(List<List<NodeBData>> transformedRecords) {

        if (transformedRecords == null || transformedRecords.isEmpty()) {
            logger.warn("No transformed data available to load");
            return 0;
        }

        logger.info("========== LOAD STARTED ==========");

        try {
            // Menggabungkan seluruh data dari setiap grup
            List<NodeBData> allNodeBData = new ArrayList<>();

            for (List<NodeBData> group : transformedRecords) {
                if (group != null) {
                    allNodeBData.addAll(group);
                }
            }

            logger.info("Total NodeB data to load: {}",
                    allNodeBData.size());

            // Mengirim seluruh data ke Repository
            int processedRows = NodeBRepository.upsertBatch(allNodeBData);
            logger.info("Total NodeB records processed: {}", processedRows);

            logger.info("========== LOAD FINISHED ==========");

            return processedRows;

        } catch (Exception e) {
            logger.error("LOAD PROCESS FAILED", e);
            throw new RuntimeException("Failed to load NodeB data", e);
        }
    }
}

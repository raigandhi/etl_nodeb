package com.example.model;

import java.util.List;
import java.util.Map;

public record InvalidNodeBData(
        Map<String, String> rawData, // Data asli dari txt
        NodeBData data, // Hasil transform
        String sourceLocation, // Posisi data di sumber
        RejectionStage rejectionStage, // Tahap terjadinya kegagalan
        List<String> rejectionReasons // Alasan terjadinya kegagalan
) {
    public InvalidNodeBData {
        rawData = Map.copyOf(rawData);
        rejectionReasons = List.copyOf(rejectionReasons);
    }
}
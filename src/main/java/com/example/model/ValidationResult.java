package com.example.model;

import java.util.List;

public record ValidationResult(
        List<NodeBData> validRecords,
        List<InvalidNodeBData> invalidRecords
) {
    public ValidationResult {
        validRecords = List.copyOf(validRecords);
        invalidRecords = List.copyOf(invalidRecords);
    }
}
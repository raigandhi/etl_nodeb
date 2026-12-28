package com.example.model;

import java.util.List;

public record InvalidNodeBData(
        NodeBData data,
        List<String> rejectionReasons
) {
    public InvalidNodeBData {
        rejectionReasons = List.copyOf(rejectionReasons);
    }
}
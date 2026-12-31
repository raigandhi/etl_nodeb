
package com.example.model;

import java.util.List;

public record TransformResult(
        List<List<TransformedNodeB>> transformedRecords, // NodeB yang berhasil di transform
        List<InvalidNodeBData> invalidRecords // NodeB yang gagal di transform
) {
}

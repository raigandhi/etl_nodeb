package com.example.repository;

import com.example.model.NodeBData;
import com.example.model.TransformedNodeB;
import com.example.model.InvalidNodeBData;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.stream.Collectors;

public class NodeBHistoryRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(NodeBHistoryRepository.class);

    private static final org.jooq.Table<?> TABLE =
            DSL.table("rai_nodeb_history");

    // Menyimpan history untuk data valid
    public static int insertValidHistory(
            DSLContext tx,
            String executionId,
            NodeBRepository.BatchResult batchResult
    ) {

        int saved = 0;

        for (NodeBRepository.NodeBLoadResult result
                : batchResult.recordResults()) {

            TransformedNodeB transformed = result.transformedNodeB();
            NodeBData data = transformed.data();

            insertHistory(
                    tx,
                    executionId,
                    data,
                    transformed.rawData(),
                    transformed.sourceLocation(),
                    result.status(),
                    null,
                    null
            );

            saved++;
        }

        logger.info("Valid NodeB history saved: {}", saved);
        return saved;
    }

    // Menyimpan history untuk data rejected
    public static int insertInvalidHistory(
            DSLContext tx,
            String executionId,
            java.util.List<InvalidNodeBData> invalidRecords
    ) {

        int saved = 0;

        for (InvalidNodeBData invalid : invalidRecords) {

            insertHistory(
                    tx,
                    executionId,
                    invalid.data(),
                    invalid.rawData(),
                    invalid.sourceLocation(),
                    "REJECTED",
                    invalid.rejectionStage().name(),
                    String.join("; ", invalid.rejectionReasons())
            );

            saved++;
        }

        logger.info("Rejected NodeB history saved: {}", saved);
        return saved;
    }

    // Proses INSERT ke tabel history
    private static void insertHistory(
            DSLContext tx,
            String executionId,
            NodeBData data,
            Map<String, String> rawData,
            String sourceLocation,
            String status,
            String rejectionStage,
            String rejectionReason
    ) {

        tx.insertInto(TABLE)
                .set(DSL.field("execution_id", SQLDataType.VARCHAR(32)), executionId)
                .set(DSL.field("nodeb_name", String.class), data == null ? null : data.nodebName())
                .set(DSL.field("nodeb_id", Long.class), data == null ? null : data.nodebId())
                .set(DSL.field("nodeb_id_raw", String.class), data == null ? null : data.nodebIdRaw())
                .set(DSL.field("subrack_no", Integer.class), data == null ? null : data.subrackNo())
                .set(DSL.field("subrack_name", String.class), data == null ? null : data.subrackName())
                .set(DSL.field("slot_no", Integer.class), data == null ? null : data.slotNo())
                .set(DSL.field("subsystem_no", Integer.class), data == null ? null : data.subsystemNo())
                .set(DSL.field("iub_trans_bearer_type", String.class), data == null ? null : data.iubTransBearerType())
                .set(DSL.field("ip_trans_apart_ind", String.class), data == null ? null : data.ipTransApartInd())
                .set(DSL.field("iub_trans_delay", Integer.class), data == null ? null : data.iubTransDelay())
                .set(DSL.field("satellite_trans_ind", Boolean.class), data == null ? null : data.satelliteTransInd())
                .set(DSL.field("nodeb_protocol_version", String.class), data == null ? null : data.nodebProtocolVersion())
                .set(DSL.field("resource_management_mode", String.class), data == null ? null : data.resourceManagementMode())
                .set(DSL.field("nodeb_trace_switch", Boolean.class), data == null ? null : data.nodebTraceSwitch())
                .set(DSL.field("nodeb_host_type", String.class), data == null ? null : data.nodebHostType())
                .set(DSL.field("peer_rnc_id", Long.class), data == null ? null : data.peerRncId())
                .set(DSL.field("peer_nodeb_id", Long.class), data == null ? null : data.peerNodebId())
                .set(DSL.field("sharing_type_of_nodeb", String.class), data == null ? null : data.sharingTypeOfNodeb())
                .set(DSL.field("cn_operator_index", Integer.class), data == null ? null : data.cnOperatorIndex())
                .set(DSL.field("dss_nodeb_flag", Boolean.class), data == null ? null : data.dssNodebFlag())
                .set(DSL.field("administrative_state", String.class), data == null ? null : data.administrativeState())
                .set(DSL.field("record_status", String.class), status)
                .set(DSL.field("rejection_stage", String.class), rejectionStage)
                .set(DSL.field("rejection_reason", String.class), rejectionReason)
                .set(DSL.field("source_location", String.class), sourceLocation)
                .set(DSL.field("raw_data", String.class), serializeRawData(rawData))
                .execute();
    }

    // Mengubah raw data menjadi teks untuk disimpan ke database
    private static String serializeRawData(Map<String, String> rawData) {

        if (rawData == null || rawData.isEmpty()) {
            return null;
        }

        return rawData.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("\n"));
    }
}

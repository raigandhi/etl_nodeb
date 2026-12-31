package com.example.repository;

import com.example.config.JooqConfig;
import com.example.model.NodeBData;
import com.example.model.TransformedNodeB;

import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;

public class NodeBRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(NodeBRepository.class);

    private static final org.jooq.Table<?> TABLE =
            DSL.table("rai_nodeb");

    // Hasil pemrosesan batch
    public record BatchResult(
            int inserted,
            int updated,
            int skipped,
            List<NodeBLoadResult> recordResults
    ) {
        public BatchResult {
            recordResults = List.copyOf(recordResults);
        }
    }

    public record NodeBLoadResult(
            TransformedNodeB transformedNodeB,
            String status
    ) {}

    // Memproses data menggunakan transaction dari Load.java
    public static BatchResult processBatch(
            DSLContext tx,
            List<TransformedNodeB> nodeBList
    ) {

        if (nodeBList == null || nodeBList.isEmpty()) {
            logger.warn("No valid NodeB data to process");
            return new BatchResult(0, 0, 0, List.of());
        }

        int inserted = 0;
        int updated = 0;
        int skipped = 0;

        List<NodeBLoadResult> recordResults = new java.util.ArrayList<>();

        logger.info("Starting NodeB batch processing: {} records", nodeBList.size());

        for (TransformedNodeB transformed : nodeBList) {

            NodeBData data = transformed.data();

            // Cari data berdasarkan NodeB ID
            Record existing = tx.select()
                    .from(TABLE)
                    .where(DSL.field("nodeb_id", Long.class)
                            .eq(data.nodebId()))
                    .fetchOne();

            String status;

            // 1. Jika NodeB ID belum ada, INSERT
            if (existing == null) {

                insertRecord(tx, data);
                inserted++;
                status = "INSERT";

                logger.debug("NodeB ID {} inserted", data.nodebId());

            } else {

                // 2. Jika data berbeda, UPDATE
                if (!isSameData(existing, data)) {

                    updateRecord(tx, data);
                    updated++;
                    status = "UPDATE";

                    logger.debug("NodeB ID {} updated", data.nodebId());

                } else {

                    // 3. Jika data sama, SKIP
                    markAsSkipped(tx, data.nodebId());
                    skipped++;
                    status = "SKIP";

                    logger.debug("NodeB ID {} skipped", data.nodebId());
                }
            }

            // Simpan hasil pemrosesan setiap record
            recordResults.add(new NodeBLoadResult(transformed, status));
        }

        logger.info("NodeB batch processing completed: inserted={}, updated={}, skipped={}", inserted, updated, skipped);

        return new BatchResult(
                inserted,
                updated,
                skipped,
                recordResults
        );
    }


    // INSERT data baru
    private static void insertRecord(
            DSLContext tx,
            NodeBData data
    ) {

        tx.insertInto(TABLE)
                .set(DSL.field("nodeb_name", String.class), data.nodebName())
                .set(DSL.field("nodeb_id", Long.class), data.nodebId())
                .set(DSL.field("subrack_no", Integer.class), data.subrackNo())
                .set(DSL.field("subrack_name", String.class), data.subrackName())
                .set(DSL.field("slot_no", Integer.class), data.slotNo())
                .set(DSL.field("subsystem_no", Integer.class), data.subsystemNo())
                .set(DSL.field("iub_trans_bearer_type", String.class), data.iubTransBearerType())
                .set(DSL.field("ip_trans_apart_ind", String.class), data.ipTransApartInd())
                .set(DSL.field("iub_trans_delay", Integer.class), data.iubTransDelay())
                .set(DSL.field("satellite_trans_ind", Boolean.class), data.satelliteTransInd())
                .set(DSL.field("nodeb_protocol_version", String.class), data.nodebProtocolVersion())
                .set(DSL.field("resource_management_mode", String.class), data.resourceManagementMode())
                .set(DSL.field("nodeb_trace_switch", Boolean.class), data.nodebTraceSwitch())
                .set(DSL.field("nodeb_host_type", String.class), data.nodebHostType())
                .set(DSL.field("peer_rnc_id", Long.class), data.peerRncId())
                .set(DSL.field("peer_nodeb_id", Long.class), data.peerNodebId())
                .set(DSL.field("sharing_type_of_nodeb", String.class), data.sharingTypeOfNodeb())
                .set(DSL.field("cn_operator_index", Integer.class), data.cnOperatorIndex())
                .set(DSL.field("dss_nodeb_flag", Boolean.class), data.dssNodebFlag())
                .set(DSL.field("administrative_state", String.class), data.administrativeState())
                .set(DSL.field("created_at", SQLDataType.TIMESTAMP), DSL.currentTimestamp())
                .set(DSL.field("updated_at", SQLDataType.TIMESTAMP), DSL.currentTimestamp())
                .set(DSL.field("load_status", String.class), "INSERT")
                .execute();
    }

    // UPDATE data yang atributnya berubah
    private static void updateRecord(
            DSLContext tx,
            NodeBData data
    ) {

        tx.update(TABLE)
                .set(DSL.field("nodeb_name", String.class), data.nodebName())
                .set(DSL.field("subrack_no", Integer.class), data.subrackNo())
                .set(DSL.field("subrack_name", String.class), data.subrackName())
                .set(DSL.field("slot_no", Integer.class), data.slotNo())
                .set(DSL.field("subsystem_no", Integer.class), data.subsystemNo())
                .set(DSL.field("iub_trans_bearer_type", String.class), data.iubTransBearerType())
                .set(DSL.field("ip_trans_apart_ind", String.class), data.ipTransApartInd())
                .set(DSL.field("iub_trans_delay", Integer.class), data.iubTransDelay())
                .set(DSL.field("satellite_trans_ind", Boolean.class), data.satelliteTransInd())
                .set(DSL.field("nodeb_protocol_version", String.class), data.nodebProtocolVersion())
                .set(DSL.field("resource_management_mode", String.class), data.resourceManagementMode())
                .set(DSL.field("nodeb_trace_switch", Boolean.class), data.nodebTraceSwitch())
                .set(DSL.field("nodeb_host_type", String.class), data.nodebHostType())
                .set(DSL.field("peer_rnc_id", Long.class), data.peerRncId())
                .set(DSL.field("peer_nodeb_id", Long.class), data.peerNodebId())
                .set(DSL.field("sharing_type_of_nodeb", String.class), data.sharingTypeOfNodeb())
                .set(DSL.field("cn_operator_index", Integer.class), data.cnOperatorIndex())
                .set(DSL.field("dss_nodeb_flag", Boolean.class), data.dssNodebFlag())
                .set(DSL.field("administrative_state", String.class), data.administrativeState())
                .set(DSL.field("updated_at", SQLDataType.TIMESTAMP), DSL.currentTimestamp())
                .set(DSL.field("load_status", String.class), "UPDATE")
                .where(DSL.field("nodeb_id", Long.class).eq(data.nodebId()))
                .execute();
    }

    // SKIP: hanya memperbarui status, bukan atribut dan timestamp
    private static void markAsSkipped(
            DSLContext tx,
            Long nodebId
    ) {

        tx.update(TABLE)
                .set(DSL.field("load_status", String.class), "SKIP")
                .where(DSL.field("nodeb_id", Long.class).eq(nodebId))
                .execute();
    }

    // Membandingkan atribut sumber yang tersimpan di tabel utama
    private static boolean isSameData(
            Record existing,
            NodeBData data
    ) {

        return Objects.equals(existing.get("nodeb_name", String.class), data.nodebName())
                && Objects.equals(existing.get("subrack_no", Integer.class), data.subrackNo())
                && Objects.equals(existing.get("subrack_name", String.class), data.subrackName())
                && Objects.equals(existing.get("slot_no", Integer.class), data.slotNo())
                && Objects.equals(existing.get("subsystem_no", Integer.class), data.subsystemNo())
                && Objects.equals(existing.get("iub_trans_bearer_type", String.class), data.iubTransBearerType())
                && Objects.equals(existing.get("ip_trans_apart_ind", String.class), data.ipTransApartInd())
                && Objects.equals(existing.get("iub_trans_delay", Integer.class), data.iubTransDelay())
                && Objects.equals(existing.get("satellite_trans_ind", Boolean.class), data.satelliteTransInd())
                && Objects.equals(existing.get("nodeb_protocol_version", String.class), data.nodebProtocolVersion())
                && Objects.equals(existing.get("resource_management_mode", String.class), data.resourceManagementMode())
                && Objects.equals(existing.get("nodeb_trace_switch", Boolean.class), data.nodebTraceSwitch())
                && Objects.equals(existing.get("nodeb_host_type", String.class), data.nodebHostType())
                && Objects.equals(existing.get("peer_rnc_id", Long.class), data.peerRncId())
                && Objects.equals(existing.get("peer_nodeb_id", Long.class), data.peerNodebId())
                && Objects.equals(existing.get("sharing_type_of_nodeb", String.class), data.sharingTypeOfNodeb())
                && Objects.equals(existing.get("cn_operator_index", Integer.class), data.cnOperatorIndex())
                && Objects.equals(existing.get("dss_nodeb_flag", Boolean.class), data.dssNodebFlag())
                && Objects.equals(existing.get("administrative_state", String.class), data.administrativeState());
    }

    // Menghitung jumlah data dalam tabel utama
    public static int countAll() {

        DSLContext dsl = JooqConfig.getDSLContext();

        try {
            int total = dsl.fetchCount(TABLE);

            logger.info("Total data currently in database: {}", total);
            return total;

        } catch (Exception e) {
            logger.error("Failed to count NodeB data", e);
            throw new RuntimeException("Failed to count NodeB data", e);
        }
    }


    // Mengambil data NodeB berdasarkan ID dari MySQL
    public static NodeBData findById(Long nodebId) {

        if (nodebId == null) {
            throw new IllegalArgumentException("NodeB ID cannot be null");

        }

        DSLContext dsl = JooqConfig.getDSLContext();

        try {

            Record record = dsl.select()
                    .from(TABLE)
                    .where(
                            DSL.field("nodeb_id", Long.class)
                                    .eq(nodebId)
                    )
                    .fetchOne();

            // Data tidak ditemukan di MySQL
            if (record == null) {
                logger.debug("NodeB ID {} not found in MySQL", nodebId);
                return null;

            }

            // Mengubah hasil query menjadi objek NodeBData
            return new NodeBData(
                    record.get("nodeb_name", String.class),
                    record.get("nodeb_id", Long.class),
                    record.get("subrack_no", Integer.class),
                    record.get("subrack_name", String.class),
                    record.get("slot_no", Integer.class),
                    record.get("subsystem_no", Integer.class),
                    record.get("iub_trans_bearer_type", String.class),
                    record.get("ip_trans_apart_ind", String.class),
                    record.get("iub_trans_delay", Integer.class),
                    record.get("satellite_trans_ind", Boolean.class),
                    record.get("nodeb_protocol_version", String.class),
                    record.get("resource_management_mode", String.class),
                    record.get("nodeb_trace_switch", Boolean.class),
                    record.get("nodeb_host_type", String.class),
                    record.get("peer_rnc_id", Long.class),
                    record.get("peer_nodeb_id", Long.class),
                    record.get("sharing_type_of_nodeb", String.class),
                    record.get("cn_operator_index", Integer.class),
                    record.get("dss_nodeb_flag", Boolean.class),
                    record.get("administrative_state", String.class),

                    // Nilai asli tidak tersedia di tabel MySQL.
                    // Gunakan representasi String dari NodeB ID.
                    String.valueOf(nodebId)
            );

        } catch (Exception e) {
            logger.error("Failed to find NodeB in MySQL. ID: {}", nodebId, e);
            throw new RuntimeException("Failed to retrieve NodeB data from MySQL", e);

        }
    }
}

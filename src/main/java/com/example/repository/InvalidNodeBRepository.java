
package com.example.repository;

import com.example.model.InvalidNodeBData;
import com.example.model.NodeBData;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InvalidNodeBRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(InvalidNodeBRepository.class);

    public static int insertBatch(
            DSLContext tx,
            List<InvalidNodeBData> invalidList
    ) {

        if (invalidList == null || invalidList.isEmpty()) {
            logger.debug("No invalid NodeB data to save");
            return 0;
        }

        logger.info("Starting invalid data insertion: {} records", invalidList.size());

        try {

            for (InvalidNodeBData invalid : invalidList) {

                // 1. Mengambil data NodeB hasil transformasi
                NodeBData data = invalid.data();

                // 2. Mengubah raw data menjadi teks
                String rawData = serializeRawData(invalid.rawData());

                // 3. Menggabungkan alasan penolakan
                String rejectionReason = String.join("; ", invalid.rejectionReasons());

                // 4. Menyimpan data invalid ke database
                tx.insertInto(DSL.table("rai_nodeb_invalid"))
                        .columns(
                                DSL.field("nodeb_name"),
                                DSL.field("nodeb_id"),
                                DSL.field("nodeb_id_raw"),
                                DSL.field("subrack_no"),
                                DSL.field("subrack_name"),
                                DSL.field("slot_no"),
                                DSL.field("subsystem_no"),
                                DSL.field("iub_trans_bearer_type"),
                                DSL.field("ip_trans_apart_ind"),
                                DSL.field("iub_trans_delay"),
                                DSL.field("satellite_trans_ind"),
                                DSL.field("nodeb_protocol_version"),
                                DSL.field("resource_management_mode"),
                                DSL.field("nodeb_trace_switch"),
                                DSL.field("nodeb_host_type"),
                                DSL.field("peer_rnc_id"),
                                DSL.field("peer_nodeb_id"),
                                DSL.field("sharing_type_of_nodeb"),
                                DSL.field("cn_operator_index"),
                                DSL.field("dss_nodeb_flag"),

                                DSL.field("administrative_state"),

                                // Kolom tambahan
                                DSL.field("raw_data"),
                                DSL.field("source_location"),
                                DSL.field("rejection_stage"),

                                DSL.field("rejection_reason")
                        )
                        .values(
                                data == null ? null : data.nodebName(),
                                data == null ? null : data.nodebId(),
                                data == null ? null : data.nodebIdRaw(),
                                data == null ? null : data.subrackNo(),
                                data == null ? null : data.subrackName(),
                                data == null ? null : data.slotNo(),
                                data == null ? null : data.subsystemNo(),
                                data == null ? null : data.iubTransBearerType(),
                                data == null ? null : data.ipTransApartInd(),
                                data == null ? null : data.iubTransDelay(),
                                data == null ? null : data.satelliteTransInd(),
                                data == null ? null : data.nodebProtocolVersion(),
                                data == null ? null : data.resourceManagementMode(),
                                data == null ? null : data.nodebTraceSwitch(),
                                data == null ? null : data.nodebHostType(),
                                data == null ? null : data.peerRncId(),
                                data == null ? null : data.peerNodebId(),
                                data == null ? null : data.sharingTypeOfNodeb(),
                                data == null ? null : data.cnOperatorIndex(),
                                data == null ? null : data.dssNodebFlag(),
                                data == null ? null : data.administrativeState(),

                                // Nilai kolom tambahan
                                rawData,
                                invalid.sourceLocation(),
                                invalid.rejectionStage().name(),

                                rejectionReason
                        )
                        .execute();
            }

            logger.info("Invalid data insertion completed: {} records saved", invalidList.size());
            return invalidList.size();

        } catch (Exception e) {

            logger.error("Failed to insert invalid NodeB data", e);
            throw new RuntimeException("Failed to save invalid NodeB data", e);
        }
    }

    // Mengubah Map raw data menjadi teks
    private static String serializeRawData(Map<String, String> rawData) {

        if (rawData == null || rawData.isEmpty()) {
            return null;
        }

        return rawData.entrySet()
                .stream()
                .map(entry ->
                        entry.getKey() + "=" + entry.getValue()
                )
                .collect(Collectors.joining("\n"));
    }
}

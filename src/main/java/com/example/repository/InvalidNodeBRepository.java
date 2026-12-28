package com.example.repository;

import com.example.config.JooqConfig;
import com.example.model.InvalidNodeBData;
import com.example.model.NodeBData;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class InvalidNodeBRepository {

    private static final Logger logger = LoggerFactory.getLogger(InvalidNodeBRepository.class);

    public static int insertBatch(List<InvalidNodeBData> invalidList) {

        if (invalidList == null || invalidList.isEmpty()) {
            logger.warn("No invalid NodeB data to save");
            return 0;
        }

        logger.info("Starting invalid data insertion: {} records", invalidList.size());

        DSLContext dsl = JooqConfig.getDSLContext();

        try {
            dsl.transaction(configuration -> {

                DSLContext tx = DSL.using(configuration);

                for (InvalidNodeBData invalid : invalidList) {

                    // Mengambil data invalid
                    NodeBData data = invalid.data();

                    // Menggabungkan seluruh alasan penolakan
                    String rejectionReason = String.join("; ", invalid.rejectionReasons());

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
                                    rejectionReason
                            )
                            .execute();
                }
            });

            logger.info("Invalid data insertion completed: {} records saved", invalidList.size());

            return invalidList.size();

        } catch (Exception e) {

            logger.error("Failed to insert invalid NodeB data", e);

            throw new RuntimeException("Failed to save invalid NodeB data", e);
        }
    }
}

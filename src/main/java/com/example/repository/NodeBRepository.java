package com.example.repository;

import com.example.config.JooqConfig;
import com.example.model.NodeBData;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class NodeBRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(NodeBRepository.class);

    public static int upsertBatch(List<NodeBData> nodeBList) {

        if (nodeBList == null || nodeBList.isEmpty()) {
            logger.warn("No NodeB data to process");
            return 0;
        }

        logger.info("Starting batch upsert: {} NodeB data",
                nodeBList.size());

        DSLContext dsl = JooqConfig.getDSLContext();

        try {
            dsl.transaction(configuration -> {

                DSLContext tx = DSL.using(configuration);

                for (NodeBData data : nodeBList) {

                    tx.insertInto(DSL.table("rai_nodeb"))
                            .columns(
                                    DSL.field("nodeb_name"),
                                    DSL.field("nodeb_id"),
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
                                    DSL.field("administrative_state")
                            )
                            .values(
                                    data.nodebName(),
                                    data.nodebId(),
                                    data.subrackNo(),
                                    data.subrackName(),
                                    data.slotNo(),
                                    data.subsystemNo(),
                                    data.iubTransBearerType(),
                                    data.ipTransApartInd(),
                                    data.iubTransDelay(),
                                    data.satelliteTransInd(),
                                    data.nodebProtocolVersion(),
                                    data.resourceManagementMode(),
                                    data.nodebTraceSwitch(),
                                    data.nodebHostType(),
                                    data.peerRncId(),
                                    data.peerNodebId(),
                                    data.sharingTypeOfNodeb(),
                                    data.cnOperatorIndex(),
                                    data.dssNodebFlag(),
                                    data.administrativeState()
                            )

                            // Jika nodeb_id sudah ada, lakukan UPDATE
                            .onDuplicateKeyUpdate()

                            .set(DSL.field("nodeb_name"), data.nodebName())
                            .set(DSL.field("subrack_no"), data.subrackNo())
                            .set(DSL.field("subrack_name"), data.subrackName())
                            .set(DSL.field("slot_no"), data.slotNo())
                            .set(DSL.field("subsystem_no"), data.subsystemNo())
                            .set(DSL.field("iub_trans_bearer_type"), data.iubTransBearerType())
                            .set(DSL.field("ip_trans_apart_ind"), data.ipTransApartInd())
                            .set(DSL.field("iub_trans_delay"), data.iubTransDelay())
                            .set(DSL.field("satellite_trans_ind"), data.satelliteTransInd())
                            .set(DSL.field("nodeb_protocol_version"), data.nodebProtocolVersion())
                            .set(DSL.field("resource_management_mode"), data.resourceManagementMode())
                            .set(DSL.field("nodeb_trace_switch"), data.nodebTraceSwitch())
                            .set(DSL.field("nodeb_host_type"), data.nodebHostType())
                            .set(DSL.field("peer_rnc_id"), data.peerRncId())
                            .set(DSL.field("peer_nodeb_id"), data.peerNodebId())
                            .set(DSL.field("sharing_type_of_nodeb"), data.sharingTypeOfNodeb())
                            .set(DSL.field("cn_operator_index"), data.cnOperatorIndex())
                            .set(DSL.field("dss_nodeb_flag"), data.dssNodebFlag())
                            .set(DSL.field("administrative_state"), data.administrativeState())
                            .set(DSL.field("imported_at"), DSL.currentTimestamp())

                            .execute();
                }
            });

            logger.info(
                    "Batch upsert completed: {} records processed",
                    nodeBList.size()
            );

            return nodeBList.size();

        } catch (Exception e) {
            logger.error("Batch upsert failed", e);

            throw new RuntimeException(
                    "Failed to upsert NodeB data", e
            );
        }
    }

    public static int countAll() {

        DSLContext dsl = JooqConfig.getDSLContext();

        try {
            int total = dsl.fetchCount(DSL.table("rai_nodeb"));

            logger.info("Total data currently in database: {}", total);

            return total;

        } catch (Exception e) {
            logger.error("Failed to count NodeB data", e);
            throw new RuntimeException("Failed to count NodeB data", e);
        }
    }
}

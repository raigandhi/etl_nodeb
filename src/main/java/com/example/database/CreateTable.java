package com.example.database;

import com.example.config.JooqConfig;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateTable {

    private static final Logger logger =
            LoggerFactory.getLogger(CreateTable.class);

    public static void createTable() {

        DSLContext dsl = JooqConfig.getDSLContext();

        try {
            logger.info("Starting create table");

            dsl.createTableIfNotExists("rai_nodeb")
                    .column("id", SQLDataType.BIGINT.identity(true).nullable(false))
                    .column("nodeb_name", SQLDataType.VARCHAR.length(255).nullable(false))
                    .column("nodeb_id", SQLDataType.BIGINT.nullable(false))
                    .column("subrack_no", SQLDataType.TINYINT.nullable(false))
                    .column("subrack_name", SQLDataType.VARCHAR.length(255).nullable(false))
                    .column("slot_no", SQLDataType.TINYINT.nullable(false))
                    .column("subsystem_no", SQLDataType.TINYINT.nullable(false))
                    .column("iub_trans_bearer_type", SQLDataType.VARCHAR.length(255).nullable(false))
                    .column("ip_trans_apart_ind", SQLDataType.VARCHAR.length(50))
                    .column("iub_trans_delay", SQLDataType.TINYINT.nullable(false))
                    .column("satellite_trans_ind", SQLDataType.BOOLEAN.nullable(false))
                    .column("nodeb_protocol_version", SQLDataType.VARCHAR.length(50).nullable(false))
                    .column("resource_management_mode", SQLDataType.VARCHAR.length(100).nullable(false))
                    .column("nodeb_trace_switch", SQLDataType.BOOLEAN.nullable(false))
                    .column("nodeb_host_type", SQLDataType.VARCHAR.length(100).nullable(false))
                    .column("peer_rnc_id", SQLDataType.BIGINT)
                    .column("peer_nodeb_id", SQLDataType.BIGINT)
                    .column("sharing_type_of_nodeb", SQLDataType.VARCHAR.length(100).nullable(false))
                    .column("cn_operator_index", SQLDataType.TINYINT.nullable(false))
                    .column("dss_nodeb_flag", SQLDataType.BOOLEAN.nullable(false))
                    .column("administrative_state", SQLDataType.VARCHAR.length(50).nullable(false))
                    .column("imported_at", SQLDataType.TIMESTAMP.defaultValue(DSL.currentTimestamp()))
                    .constraints(
                            DSL.constraint("pk_rai_nodeb").primaryKey("id"),
                            DSL.constraint("uq_rai_nodeb_nodeb_id").unique("nodeb_id")
                    )

                    .execute();

            logger.info("Done creating table rai_nodeb");

        } catch (Exception e) {
            logger.error("Table creation failed", e);
            throw new RuntimeException(e);
        }
    }
}

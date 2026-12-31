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
            logger.info("Starting table creation");

            // 1. Main table: rai_nodeb
            dsl.createTableIfNotExists("rai_nodeb")
                    .column("id", SQLDataType.BIGINT.identity(true).nullable(false))
                    .column("nodeb_name", SQLDataType.VARCHAR(255).nullable(false))
                    .column("nodeb_id", SQLDataType.BIGINT.nullable(false))
                    .column("subrack_no", SQLDataType.TINYINT.nullable(false))
                    .column("subrack_name", SQLDataType.VARCHAR(255).nullable(false))
                    .column("slot_no", SQLDataType.TINYINT.nullable(false))
                    .column("subsystem_no", SQLDataType.TINYINT.nullable(false))
                    .column("iub_trans_bearer_type", SQLDataType.VARCHAR(255).nullable(false))
                    .column("ip_trans_apart_ind", SQLDataType.VARCHAR(50))
                    .column("iub_trans_delay", SQLDataType.TINYINT.nullable(false))
                    .column("satellite_trans_ind", SQLDataType.BOOLEAN.nullable(false))
                    .column("nodeb_protocol_version", SQLDataType.VARCHAR(50).nullable(false))
                    .column("resource_management_mode", SQLDataType.VARCHAR(100).nullable(false))
                    .column("nodeb_trace_switch", SQLDataType.BOOLEAN.nullable(false))
                    .column("nodeb_host_type", SQLDataType.VARCHAR(100).nullable(false))
                    .column("peer_rnc_id", SQLDataType.BIGINT)
                    .column("peer_nodeb_id", SQLDataType.BIGINT)
                    .column("sharing_type_of_nodeb", SQLDataType.VARCHAR(100).nullable(false))
                    .column("cn_operator_index", SQLDataType.TINYINT.nullable(false))
                    .column("dss_nodeb_flag", SQLDataType.BOOLEAN.nullable(false))
                    .column("administrative_state", SQLDataType.VARCHAR(50).nullable(false))

                    // Created and updated timestamps
                    .column("created_at", SQLDataType.TIMESTAMP.nullable(false))
                    .column("updated_at", SQLDataType.TIMESTAMP.nullable(false))

                    // Last loading action
                    .column("load_status", SQLDataType.VARCHAR(50).nullable(false))

                    .constraints(
                            DSL.constraint("pk_rai_nodeb").primaryKey("id"),
                            DSL.constraint("uq_rai_nodeb_nodeb_id").unique("nodeb_id")
                    )
                    .execute();

            logger.info("Main table rai_nodeb is ready");

            // 2. Invalid table: rai_nodeb_invalid
            dsl.createTableIfNotExists("rai_nodeb_invalid")
                    .column("id", SQLDataType.BIGINT.identity(true).nullable(false))
                    .column("nodeb_name", SQLDataType.VARCHAR(255))
                    .column("nodeb_id", SQLDataType.BIGINT)
                    .column("nodeb_id_raw", SQLDataType.VARCHAR(255))
                    .column("subrack_no", SQLDataType.TINYINT)
                    .column("subrack_name", SQLDataType.VARCHAR(255))
                    .column("slot_no", SQLDataType.TINYINT)
                    .column("subsystem_no", SQLDataType.TINYINT)
                    .column("iub_trans_bearer_type", SQLDataType.VARCHAR(255))
                    .column("ip_trans_apart_ind", SQLDataType.VARCHAR(50))
                    .column("iub_trans_delay", SQLDataType.TINYINT)
                    .column("satellite_trans_ind", SQLDataType.BOOLEAN)
                    .column("nodeb_protocol_version", SQLDataType.VARCHAR(50))
                    .column("resource_management_mode", SQLDataType.VARCHAR(100))
                    .column("nodeb_trace_switch", SQLDataType.BOOLEAN)
                    .column("nodeb_host_type", SQLDataType.VARCHAR(100))
                    .column("peer_rnc_id", SQLDataType.BIGINT)
                    .column("peer_nodeb_id", SQLDataType.BIGINT)
                    .column("sharing_type_of_nodeb", SQLDataType.VARCHAR(100))
                    .column("cn_operator_index", SQLDataType.TINYINT)
                    .column("dss_nodeb_flag", SQLDataType.BOOLEAN)
                    .column("administrative_state", SQLDataType.VARCHAR(50))

                    // Original raw data
                    .column("raw_data", SQLDataType.CLOB)

                    // Source location
                    .column("source_location", SQLDataType.VARCHAR(100))

                    // Stage where rejection occurred
                    .column("rejection_stage", SQLDataType.VARCHAR(30))

                    // Rejection information
                    .column("rejection_reason", SQLDataType.CLOB)
                    .column("rejected_at", SQLDataType.TIMESTAMP.defaultValue(DSL.currentTimestamp()))

                    .constraints(
                            DSL.constraint("pk_rai_nodeb_invalid")
                                    .primaryKey("id")
                    )
                    .execute();

            logger.info("Invalid table rai_nodeb_invalid is ready");

            // 3. Execution history table: rai_etl_execution_history
            dsl.createTableIfNotExists("rai_etl_execution_history")
                    .column("execution_id", SQLDataType.BIGINT.identity(true).nullable(false))
                    .column("start_time", SQLDataType.TIMESTAMP.nullable(false))
                    .column("end_time", SQLDataType.TIMESTAMP)
                    .column("execution_status", SQLDataType.VARCHAR(20).nullable(false))
                    .column("total_processed_records", SQLDataType.INTEGER.defaultValue(0).nullable(false))
                    .column("total_failed_records", SQLDataType.INTEGER.defaultValue(0).nullable(false))
                    .column("error_message", SQLDataType.CLOB)

                    .constraints(DSL.constraint("pk_rai_etl_execution_history")
                            .primaryKey("execution_id"))

                    .execute();

            logger.info("Execution history table rai_etl_execution_history is ready");


// 4. NodeB history table: rai_nodeb_history
            dsl.createTableIfNotExists("rai_nodeb_history")
                    .column("history_id", SQLDataType.BIGINT.identity(true).nullable(false))
                    .column("execution_id", SQLDataType.BIGINT.nullable(false))

                    // NodeB attributes
                    .column("nodeb_name", SQLDataType.VARCHAR(255))
                    .column("nodeb_id", SQLDataType.BIGINT)
                    .column("nodeb_id_raw", SQLDataType.VARCHAR(255))
                    .column("subrack_no", SQLDataType.TINYINT)
                    .column("subrack_name", SQLDataType.VARCHAR(255))
                    .column("slot_no", SQLDataType.TINYINT)
                    .column("subsystem_no", SQLDataType.TINYINT)
                    .column("iub_trans_bearer_type", SQLDataType.VARCHAR(255))
                    .column("ip_trans_apart_ind", SQLDataType.VARCHAR(50))
                    .column("iub_trans_delay", SQLDataType.TINYINT)
                    .column("satellite_trans_ind", SQLDataType.BOOLEAN)
                    .column("nodeb_protocol_version", SQLDataType.VARCHAR(50))
                    .column("resource_management_mode", SQLDataType.VARCHAR(100))
                    .column("nodeb_trace_switch", SQLDataType.BOOLEAN)
                    .column("nodeb_host_type", SQLDataType.VARCHAR(100))
                    .column("peer_rnc_id", SQLDataType.BIGINT)
                    .column("peer_nodeb_id", SQLDataType.BIGINT)
                    .column("sharing_type_of_nodeb", SQLDataType.VARCHAR(100))
                    .column("cn_operator_index", SQLDataType.TINYINT)
                    .column("dss_nodeb_flag", SQLDataType.BOOLEAN)
                    .column("administrative_state", SQLDataType.VARCHAR(50))

                    // Processing information
                    .column("record_status", SQLDataType.VARCHAR(20).nullable(false))
                    .column("rejection_stage", SQLDataType.VARCHAR(30))
                    .column("rejection_reason", SQLDataType.CLOB)
                    .column("source_location", SQLDataType.VARCHAR(100))
                    .column("raw_data", SQLDataType.CLOB)

                    // Snapshot timestamp
                    .column("recorded_at", SQLDataType.TIMESTAMP.defaultValue(DSL.currentTimestamp()).nullable(false))

                    .constraints(
                            DSL.constraint("pk_rai_nodeb_history")
                                    .primaryKey("history_id")
                    )
                    .execute();

            logger.info("NodeB history table rai_nodeb_history is ready");

            logger.info("Table creation completed");

        } catch (Exception e) {
            logger.error("Table creation failed", e);
            throw new RuntimeException("Failed to create tables", e);
        }
    }
}

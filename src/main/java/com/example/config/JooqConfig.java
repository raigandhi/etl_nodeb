package com.example.config;

import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JooqConfig {

    private static final Logger logger = LoggerFactory.getLogger(JooqConfig.class);

    private static DSLContext dslContext;

    public static synchronized DSLContext getDSLContext() {

        if (dslContext == null) {

            dslContext = DSL.using(DatabaseConnection.getDataSource(), SQLDialect.MYSQL);

            logger.info("jOOQ DSLContext Created");
        }

        return dslContext;
    }
}

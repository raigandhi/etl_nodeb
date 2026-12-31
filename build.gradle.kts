plugins {
    id("application")
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories { mavenCentral() }

java {toolchain{languageVersion.set(JavaLanguageVersion.of(17))}}

dependencies {
    // Database connection pool
    implementation("com.zaxxer:HikariCP:5.1.0")

    // MySQL driver
    implementation("com.mysql:mysql-connector-j:8.4.0")

    // jOOQ
    implementation("org.jooq:jooq:3.18.2")

    // Logging
    implementation("org.slf4j:slf4j-api:2.0.16")
    runtimeOnly("ch.qos.logback:logback-classic:1.4.11")

    // Redis client
    implementation("redis.clients:jedis:5.1.2")

    // JSON serialization untuk Redis Cache
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.3")
}

application {mainClass.set("com.example.Main") }

tasks.shadowJar {
    archiveBaseName.set("ETL-Application")
    archiveVersion.set("1.0")
    archiveClassifier.set("")

    manifest {
        attributes(
            "Main-Class" to "com.example.Main"
        )
    }
}
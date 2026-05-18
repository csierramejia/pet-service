plugins {
    id("io.micronaut.application") version "4.4.4"
    id("io.micronaut.test-resources") version "4.4.4"
}

version = "0.1.0"
group = "com.petshub"

java {
    // Gradle will download JDK 21 automatically if your system JDK is older.
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Micronaut core
    annotationProcessor("io.micronaut:micronaut-http-validation")
    annotationProcessor("io.micronaut.serde:micronaut-serde-processor")
    annotationProcessor("io.micronaut.openapi:micronaut-openapi")

    implementation("io.micronaut:micronaut-http-server-netty")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
    implementation("io.micronaut.validation:micronaut-validation")

    // Swagger annotations are required at compile time when using @OpenAPIDefinition
    compileOnly("io.swagger.core.v3:swagger-annotations:2.2.22")

    // MongoDB (sync driver)
    implementation("io.micronaut.mongodb:micronaut-mongo-sync")

    // Kafka producer
    implementation("io.micronaut.kafka:micronaut-kafka")

    // Jackson JSR-310 for serializing Instant / LocalDate in Kafka events
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

    // Logging
    runtimeOnly("ch.qos.logback:logback-classic")

    // YAML config parsing (Micronaut no longer bundles SnakeYAML by default)
    runtimeOnly("org.yaml:snakeyaml")

    // Test
    testImplementation("io.micronaut.test:micronaut-test-junit5")
    testImplementation("io.micronaut:micronaut-http-client")
    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testImplementation("org.testcontainers:junit-jupiter:1.20.4")
    testImplementation("org.testcontainers:mongodb:1.20.4")
    testImplementation("org.testcontainers:kafka:1.20.4")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
}

application {
    mainClass.set("com.petshub.pet.Application")
}

micronaut {
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("com.petshub.pet.*")
    }
    testResources {
        additionalModules.add("kafka")
        additionalModules.add("mongodb")
    }
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}

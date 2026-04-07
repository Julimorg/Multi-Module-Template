object Versions {
    // Spring
    const val springBoot        = "3.3.0"
    const val springDependency  = "1.1.5"

    // Database
    const val postgresql        = "42.7.3"
    const val liquibase         = "4.27.0"

    // Cache & Messaging
    const val redis             = "3.3.0"
    const val kafka             = "3.3.0"

    // Search
    const val elasticsearch     = "3.3.0"

    // Security
    const val jjwt              = "0.12.5"

    // Utilities
    const val mapstruct         = "1.5.5.Final"
    const val lombok            = "1.18.32"
    const val lombokMapstruct   = "0.2.0"

    // Storage
    const val awsS3             = "2.25.60"

    // Invoice / PDF
    const val itext             = "8.0.4"
    const val jasperreports     = "6.21.3"

    // Email
    const val javaMail          = "3.3.0"
    const val thymeleaf         = "3.3.0"

    // WebSocket
    const val socketio          = "2.0.9"

    // Test
    const val testcontainers    = "1.19.8"
}

object Libs {
    // --- Spring Boot Starters ---
    const val springWeb             = "org.springframework.boot:spring-boot-starter-web"
    const val springDataJpa         = "org.springframework.boot:spring-boot-starter-data-jpa"
    const val springDataRedis       = "org.springframework.boot:spring-boot-starter-data-redis"
    const val springKafka           = "org.springframework.kafka:spring-kafka"
    const val springDataES          = "org.springframework.boot:spring-boot-starter-data-elasticsearch"
    const val springSecurity        = "org.springframework.boot:spring-boot-starter-security"
    const val springValidation      = "org.springframework.boot:spring-boot-starter-validation"
    const val springMail            = "org.springframework.boot:spring-boot-starter-mail"
    const val springThymeleaf       = "org.springframework.boot:spring-boot-starter-thymeleaf"
    const val springActuator        = "org.springframework.boot:spring-boot-starter-actuator"
    const val springTest            = "org.springframework.boot:spring-boot-starter-test"

    // --- Database ---
    const val postgresql            = "org.postgresql:postgresql:${Versions.postgresql}"
    const val liquibase             = "org.liquibase:liquibase-core:${Versions.liquibase}"

    // --- Security / JWT ---
    const val jjwtApi              = "io.jsonwebtoken:jjwt-api:${Versions.jjwt}"
    const val jjwtImpl             = "io.jsonwebtoken:jjwt-impl:${Versions.jjwt}"
    const val jjwtJackson          = "io.jsonwebtoken:jjwt-jackson:${Versions.jjwt}"

    // --- Utilities ---
    const val mapstruct             = "org.mapstruct:mapstruct:${Versions.mapstruct}"
    const val mapstructProcessor    = "org.mapstruct:mapstruct-processor:${Versions.mapstruct}"
    const val lombok                = "org.projectlombok:lombok:${Versions.lombok}"
    const val lombokMapstruct       = "org.projectlombok:lombok-mapstruct-binding:${Versions.lombokMapstruct}"

    // --- Storage ---
    const val awsS3                 = "software.amazon.awssdk:s3:${Versions.awsS3}"

    // --- Invoice ---
    const val itextCore             = "com.itextpdf:itext-core:${Versions.itext}"
    const val itextBouncy           = "com.itextpdf:bouncy-castle-adapter:${Versions.itext}"

    // --- WebSocket ---
    const val socketio              = "com.corundumstudio.socketio:netty-socketio:${Versions.socketio}"

    // --- Test ---
    const val testcontainersJunit   = "org.testcontainers:junit-jupiter:${Versions.testcontainers}"
    const val testcontainersPostgres= "org.testcontainers:postgresql:${Versions.testcontainers}"
    const val testcontainersKafka   = "org.testcontainers:kafka:${Versions.testcontainers}"
}

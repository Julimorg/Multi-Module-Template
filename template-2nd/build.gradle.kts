plugins {
    id("org.springframework.boot")    version "3.3.0" apply false
    id("io.spring.dependency-management") version "1.1.5" apply false
    id("java")
}

// ─── Áp dụng config chung cho TẤT CẢ subproject ──────
subprojects {
    apply(plugin = "java")
    apply(plugin = "io.spring.dependency-management")

    group   = "com.ecommerce"
    version = "1.0.0"

    java {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    // Import Spring Boot BOM → không cần khai báo version cho Spring libs
     dependencyManagement {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:${Versions.springBoot}")
        }
    }

    repositories {
        mavenCentral()
    }

    // ─── Dependencies chung cho MỌI module ────────────
    dependencies {
        // Lombok — dùng khắp nơi
        compileOnly(Libs.lombok)
        annotationProcessor(Libs.lombok)

        // MapStruct — mapping DTO ↔ Entity
        implementation(Libs.mapstruct)
        annotationProcessor(Libs.mapstructProcessor)
        annotationProcessor(Libs.lombokMapstruct)

        // Test
        testImplementation(Libs.springTest)
    }

    // ─── Compile options ──────────────────────────────
    tasks.withType<JavaCompile> {
        options.compilerArgs.addAll(listOf(
            "-Amapstruct.defaultComponentModel=spring",
            "-Amapstruct.unmappedTargetPolicy=IGNORE"
        ))
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}

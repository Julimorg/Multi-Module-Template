// app-bootstrap: Entry point duy nhất — kéo tất cả modules vào đây
// Chỉ có main class, application.yml, không có business logic

plugins {
    id("org.springframework.boot")  // Chỉ apply ở đây để tạo executable JAR
}

dependencies {
    // ─── Common ───────────────────────────────────────
    implementation(project(":common:common-dto"))
    implementation(project(":common:common-exception"))
    implementation(project(":common:common-utils"))

    // ─── Infrastructure ───────────────────────────────
    implementation(project(":infrastructure:infra-database"))
    implementation(project(":infrastructure:infra-redis"))
    implementation(project(":infrastructure:infra-kafka"))
    implementation(project(":infrastructure:infra-elasticsearch"))
    implementation(project(":infrastructure:infra-email"))
    implementation(project(":infrastructure:infra-storage"))

    // ─── Business Modules ─────────────────────────────
    implementation(project(":modules:module-auth"))
    implementation(project(":modules:module-user"))
    implementation(project(":modules:module-product"))
    implementation(project(":modules:module-order"))
    implementation(project(":modules:module-notification"))
    implementation(project(":modules:module-invoice"))

    // Actuator — health check, metrics
    implementation(Libs.springActuator)
}

// Tạo executable JAR
tasks.getByName<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("ecommerce.jar")
}

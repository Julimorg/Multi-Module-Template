// infra-database: JPA entities, repositories, DB config

dependencies {
    implementation(project(":common:common-utils"))

    implementation(Libs.springDataJpa)
    implementation(Libs.springValidation)

    runtimeOnly(Libs.postgresql)
    implementation(Libs.liquibase)

    // Test với real DB
    testImplementation(Libs.testcontainersJunit)
    testImplementation(Libs.testcontainersPostgres)
}

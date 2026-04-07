// infra-kafka: Kafka producer/consumer config, serializers

dependencies {
    implementation(project(":common:common-dto"))   // Dùng Event DTOs
    implementation(project(":common:common-utils"))

    implementation(Libs.springKafka)

    testImplementation(Libs.testcontainersKafka)
}

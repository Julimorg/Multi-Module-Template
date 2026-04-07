// module-notification: Email + SocketIO realtime
// Consume Kafka events → gửi thông báo

dependencies {
    implementation(project(":common:common-dto"))
    implementation(project(":common:common-utils"))
    implementation(project(":infrastructure:infra-kafka"))   // Consume events
    implementation(project(":infrastructure:infra-email"))   // Gửi email

    implementation(Libs.springWeb)
    implementation(Libs.socketio)                            // Realtime notification
}

// infra-email: SMTP config, email template engine

dependencies {
    implementation(project(":common:common-utils"))
    implementation(Libs.springMail)
    implementation(Libs.springThymeleaf)   // Template HTML email
}

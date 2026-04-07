// module-auth: JWT, OAuth2, Digital Signature, Refresh Token

dependencies {
    implementation(project(":common:common-dto"))
    implementation(project(":common:common-exception"))
    implementation(project(":common:common-utils"))
    implementation(project(":infrastructure:infra-database"))
    implementation(project(":infrastructure:infra-redis"))   // Lưu refresh token

    implementation(Libs.springWeb)
    implementation(Libs.springSecurity)
    implementation(Libs.springValidation)

    // JWT
    implementation(Libs.jjwtApi)
    runtimeOnly(Libs.jjwtImpl)
    runtimeOnly(Libs.jjwtJackson)
}

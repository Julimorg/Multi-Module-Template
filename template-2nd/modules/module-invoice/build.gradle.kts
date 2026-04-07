// module-invoice: Hóa đơn điện tử, PDF export, chữ ký số

dependencies {
    implementation(project(":common:common-dto"))
    implementation(project(":common:common-exception"))
    implementation(project(":common:common-utils"))
    implementation(project(":infrastructure:infra-database"))
    implementation(project(":infrastructure:infra-storage"))  // Lưu file PDF lên S3

    implementation(Libs.springWeb)
    implementation(Libs.springSecurity)

    // PDF Generation
    implementation(Libs.itextCore)
    implementation(Libs.itextBouncy)                          // Chữ ký số
}

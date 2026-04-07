// module-product: Sản phẩm, danh mục, tồn kho, tìm kiếm ES

dependencies {
    implementation(project(":common:common-dto"))
    implementation(project(":common:common-exception"))
    implementation(project(":common:common-utils"))
    implementation(project(":infrastructure:infra-database"))
    implementation(project(":infrastructure:infra-elasticsearch"))  // Full-text search
    implementation(project(":infrastructure:infra-redis"))          // Cache product detail
    implementation(project(":infrastructure:infra-storage"))        // Upload ảnh sản phẩm
    implementation(project(":infrastructure:infra-kafka"))          // Publish product events

    implementation(Libs.springWeb)
    implementation(Libs.springSecurity)
    implementation(Libs.springValidation)
}

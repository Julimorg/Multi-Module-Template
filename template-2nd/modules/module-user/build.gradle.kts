// module-user: Profile, địa chỉ, wishlist, thống kê chi tiêu

dependencies {
    implementation(project(":common:common-dto"))
    implementation(project(":common:common-exception"))
    implementation(project(":common:common-utils"))
    implementation(project(":infrastructure:infra-database"))
    implementation(project(":infrastructure:infra-redis"))      // Cache wishlist

    implementation(Libs.springWeb)
    implementation(Libs.springSecurity)
    implementation(Libs.springValidation)
}

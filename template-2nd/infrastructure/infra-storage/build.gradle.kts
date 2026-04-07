// infra-storage: File/image upload (S3 hoặc MinIO)

dependencies {
    implementation(project(":common:common-utils"))
    implementation(Libs.awsS3)
}

plugins {
    id("java-library-conventions")
}

dependencies {
    api(project(":common-gis"))
    implementation(project(":common-core"))
    implementation(project(":common-json"))
    implementation(project(":common-mybatis"))
    implementation(project(":common-web"))

    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.h2)
}

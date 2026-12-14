plugins {
    id("java-library-conventions")
}

dependencies {
    implementation(project(":common-core"))
    implementation(project(":common-json"))
    implementation(project(":common-mybatis"))
    implementation(project(":common-web"))
}

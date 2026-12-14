plugins {
    id("java-library-conventions")
}

dependencies {
    implementation(project(":common-core"))
    implementation(project(":common-json"))
    api(project(":common-mybatis"))
    implementation(project(":common-web"))
}

plugins {
    id("java-library-conventions")
}

dependencies {
    api(project(":common-core"))
    api(libs.spring.boot.starter.jackson)
}

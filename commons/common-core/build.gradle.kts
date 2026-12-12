plugins {
    id("java-library-conventions")
}

dependencies {
    api(libs.spring.context.support)
    api(libs.spring.web)
    api(libs.spring.boot.starter.validation)
    api(libs.spring.boot.starter.aspectj)
    api(libs.commons.lang3)
    compileOnlyApi(libs.jakarta.servlet.api)
    api(libs.hutool.core)
    api(libs.hutool.http)
    api(libs.hutool.extra)
    runtimeOnly(libs.spring.boot.properties.migrator)
    api(libs.mapstruct.plus.spring.boot.starter)
    api(libs.ip2region)
}

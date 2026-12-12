plugins {
    id("spring-boot-library-conventions")
}

dependencies {
    api(project(":common-json"))

    api(libs.spring.boot.starter.web)
    api(libs.spring.boot.starter.actuator)
    api(libs.hutool.captcha)
    api(libs.hutool.crypto)
}

plugins {
    id("spring-boot-library-conventions")
}

dependencies {
    api(project(":common-core"))
    implementation(project(":common-json"))

    api(libs.dynamic.datasource.boot4)
    api(libs.mybatis.plus.boot4)
    api(libs.mybatis.plus.jsqlparser)
    api(libs.mybatis.plus.join.starter)
    compileOnly(libs.spring.boot.actuator)
    testImplementation(libs.spring.boot.actuator)
}

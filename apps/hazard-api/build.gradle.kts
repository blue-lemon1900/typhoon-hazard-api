plugins {
    id("spring-boot-app-conventions")
}

description = "台风灾害风险评估 API 服务入口模块，独立部署"

dependencies {
    // 引入业务模块
    implementation(project(":module-example"))
    runtimeOnly(libs.postgresql)
}

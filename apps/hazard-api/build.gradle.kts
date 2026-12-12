plugins {
    id("spring-boot-app-conventions")
}

description = "台风灾害风险评估 API 服务入口模块，独立部署"

dependencies {
    // 引入公共模块
    implementation(project(":common-core"))

    // Spring Boot Web Starter（如果是 Web 应用）
    implementation("org.springframework.boot:spring-boot-starter-web")
}

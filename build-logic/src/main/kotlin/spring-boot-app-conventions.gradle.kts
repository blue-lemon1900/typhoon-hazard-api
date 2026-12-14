/**
 * Spring Boot 应用约定插件
 * 适用于 apps 中的 Spring Boot 可执行应用模块
 */
plugins {
    java
    id("org.springframework.boot")
    idea
}

group = "org.lemon"
version = "1.0-SNAPSHOT"

// 用子模块名作为 IDEA 模块名，不再带 rootProject.name 前缀
idea {
    module {
        name = project.name
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

// 保留方法参数名，Spring 反射需要
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// 通过 VersionCatalogsExtension 运行时 API 访问根项目共享的 libs catalog。
// precompiled script plugin 不支持 libs.xxx 类型安全访问器（gradle/gradle#15383）。
val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    // Spring Boot BOM 管理所有 Spring 相关依赖版本
    implementation(platform(libs.findLibrary("spring-boot-bom").get()))
    annotationProcessor(platform(libs.findLibrary("spring-boot-bom").get()))

    // Spring Boot 核心启动器
    implementation(libs.findLibrary("spring-boot-starter").get())

    // Lombok — 应用模块同样使用，统一在此声明
    compileOnly(libs.findLibrary("lombok").get())
    annotationProcessor(libs.findLibrary("lombok").get())
    // Spring Boot 要求 Lombok 处理器先于配置元数据处理器执行。
    annotationProcessor(libs.findLibrary("spring-boot-configuration-processor").get())

    // 测试依赖
    testImplementation(platform(libs.findLibrary("spring-boot-bom").get()))
    testImplementation(libs.findLibrary("spring-boot-starter-test").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

/**
 * Java 库约定插件
 * 适用于 commons 和 modules 中的库模块
 */
plugins {
    `java-library`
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
    // Spring Boot BOM — 对齐由 Spring Boot 管理的库版本
    // annotationProcessor 是独立配置，不继承 implementation(platform(...))，需单独引入
    implementation(platform(libs.findLibrary("spring-boot-bom").get()))
    annotationProcessor(platform(libs.findLibrary("spring-boot-bom").get()))

    // Lombok — 几乎所有库模块都需要，统一在此声明
    compileOnly(libs.findLibrary("lombok").get())
    annotationProcessor(libs.findLibrary("lombok").get())

    // JUnit 测试依赖
    testImplementation(platform(libs.findLibrary("junit-bom").get()))
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

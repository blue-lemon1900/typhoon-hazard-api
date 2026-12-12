/**
 * Java 应用约定插件
 * 适用于 apps 中的可执行应用模块
 */
plugins {
    java
    application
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
    // JUnit 测试依赖
    testImplementation(platform(libs.findLibrary("junit-bom").get()))
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

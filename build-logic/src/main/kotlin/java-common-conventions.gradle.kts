/**
 * Java 通用约定插件
 * 适用于所有 Java 模块的基础配置（备用，通常不直接使用）
 */
plugins {
    java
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

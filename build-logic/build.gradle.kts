// build-logic 自身的构建文件
plugins {
    // kotlin-dsl 插件让我们可以用 Kotlin 编写约定插件（.gradle.kts 文件）
    `kotlin-dsl`
}

// build-logic 是独立构建，不继承主构建的 JDK 安装路径配置。
// 使用运行 Gradle 的 JDK 编译，统一生成 Java 25 兼容字节码。
java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25)
    }
}

// 通过 VersionCatalogsExtension 访问根项目的版本目录
val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    // 将 Spring Boot Gradle 插件加入 build-logic 的编译类路径。
    // 这样 src/main/kotlin/ 下的约定插件才能使用 Spring Boot 插件
    implementation(libs.findLibrary("spring-boot-gradle-plugin").get())
}

plugins {
    id("java-library-conventions")
}

dependencies {
    api(project(":common-gis"))
    implementation(project(":common-core"))
    implementation(project(":common-json"))
    implementation(project(":common-mybatis"))
    implementation(project(":common-web"))

    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.h2)
}

// 将手动危险图测试使用的 -D 参数传递给测试 fork 进程。
tasks.withType<Test>().configureEach {
    testLogging {
        showStandardStreams = true
    }

    listOf(
        "hazard.typhoon-id",
        "hazard.python-base-url",
        "hazard.resolution-m",
        "hazard.output-dir"
    ).forEach { propertyName ->
        providers.systemProperty(propertyName).orNull?.let { propertyValue ->
            systemProperty(propertyName, propertyValue)
        }
    }
}

// 仅显式运行时调用 Python 并生成危险图。
tasks.register<JavaExec>("generateHazardMaps") {
    group = "application"
    description = "根据传入的台风 ID 手动生成危险图"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "org.lemon.model.example.hazard.HazardMapGenerator"
    workingDir = rootProject.projectDir
}

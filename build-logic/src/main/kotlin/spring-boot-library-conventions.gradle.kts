/**
 * Spring Boot 库约定插件（增强层）
 * 在 java-library-conventions 基础上，额外提供：
 *   - spring-boot-configuration-processor（@ConfigurationProperties 元数据生成）
 * 适用于 commons / modules 中需要与 Spring Boot 配置体系集成的库模块。
 * 纯工具类库（不涉及 Spring 配置）继续使用 java-library-conventions 即可。
 */
plugins {
    id("java-library-conventions")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    annotationProcessor(libs.findLibrary("spring-boot-configuration-processor").get())
}

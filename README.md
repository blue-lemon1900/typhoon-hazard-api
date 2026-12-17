# Typhoon Hazard API

台风灾害风险评估后端服务，基于 Spring Boot 4.2.0 的 Gradle 多模块项目。

## 免责说明

本项目提供的台风危险性评估结果仅供信息参考，不构成预报、预警或应急指挥建议，也不能替代气象、海洋等主管部门发布的正式信息。结果受输入数据、模型假设和处理分辨率等因素影响，可能存在误差或延迟。使用者应结合官方信息和实际情况独立判断，并自行承担依据本项目结果采取行动所产生的风险。

## 技术栈

| 组件 | 版本 |
|---|---|
| Java | 25 |
| Gradle | 9.9.4 |
| Spring Boot | 4.2.0 |
| GeoTools | 35.2 |
| JUnit | 6.0.0 |

---

## 项目结构

```
typhoon-hazard-api/
├── build-logic/          # 约定插件（composite build）
│   └── src/main/kotlin/
│       ├── java-library-conventions.gradle.kts         # 基础库约定
│       ├── spring-boot-library-conventions.gradle.kts  # 增强库约定（@ConfigurationProperties）
│       └── spring-boot-app-conventions.gradle.kts      # Spring Boot 应用约定
├── commons/              # 公共库模块
├── modules/              # 业务逻辑模块
├── apps/                 # 服务入口模块
├── gradle/
│   ├── libs.versions.toml   # 统一版本目录
│   └── wrapper/
└── settings.gradle.kts
```

---

## 模块说明

| Gradle 项目 | 源码目录 | 约定插件 | 职责 |
|---|---|---|---|
| `:hazard-api` | [apps/hazard-api](apps/hazard-api) | `spring-boot-app-conventions` | Spring Boot 服务入口、环境配置、可执行 JAR 打包 |
| `:common-core` | [commons/common-core](commons/common-core) | `java-library-conventions` | 公共基础工具：常量、异常、校验、工具类、对象映射、IP 解析 |
| `:common-gis` | [commons/common-gis](commons/common-gis) | `java-library-conventions` | 使用 GeoTools 编码 GeoJSON 点集、处理 WGS84 经纬度和地图视窗 |
| `:common-json` | [commons/common-json](commons/common-json) | `java-library-conventions` | Jackson 配置、序列化与反序列化封装 |
| `:common-web` | [commons/common-web](commons/common-web) | `spring-boot-library-conventions` | Web 过滤器、全局异常处理、响应封装、验证码 |
| `:common-mybatis` | [commons/common-mybatis](commons/common-mybatis) | `spring-boot-library-conventions` | 多数据源、MyBatis-Plus 集成、分页、SQL 日志与配置元数据 |
| `:module-example` | [modules/module-example](modules/module-example) | `java-library-conventions` | [台风列表、实测轨迹、预报轨迹和站点影响查询](modules/module-example/README.md#台风查询接口) |

模块间依赖关系：

```
:hazard-api
    └── :module-example (implementation)

:module-example
    ├── :common-gis (api)
    ├── :common-core (implementation)
    ├── :common-json (implementation)
    ├── :common-mybatis (implementation)
    └── :common-web (implementation)

:common-json
    └── :common-core

:common-web
    └── :common-json

:common-mybatis
    ├── :common-core  (api)
    └── :common-json  (implementation)
```

---

## 本地开发

### 前置要求

安装 **JDK 25**。项目通过 `gradle.properties` 中的 `org.gradle.java.installations.paths` 指定安装路径（Homebrew 路径已预配置），Gradle Wrapper 会自动下载 Gradle 9.9.4 并校验 SHA-256。

```bash
# 确认 Gradle 识别到 JDK 25
./gradlew -q javaToolchains

# 查看所有模块
./gradlew projects
```

### 常用命令

```bash
# 构建全部模块
./gradlew build

# 运行测试
./gradlew test

# 验证 GIS 组件与地图查询
./gradlew :common-gis:build :module-example:build

# 启动 API 服务（dev 配置，端口 8080）
./gradlew :hazard-api:bootRun

# 打包可执行 JAR → apps/hazard-api/build/libs/
./gradlew :hazard-api:bootJar

# 清理构建产物
./gradlew clean

# 查看某模块的依赖树
./gradlew :common-mybatis:dependencies --configuration compileClasspath
```

环境配置文件位于 `apps/hazard-api/src/main/resources/`：

| 文件 | 说明 |
|---|---|
| `application.yml` | 基础配置，默认激活 `dev` profile |
| `application-dev.yml` | 本地开发配置 |
| `application-prod.yml` | 生产环境配置 |

---

## 添加新模块

**1. 创建模块目录和构建文件**

```bash
mkdir -p modules/example/src/main/java
touch modules/example/build.gradle.kts
```

**2. 在 `settings.gradle.kts` 中注册**（平级命名 + 目录映射）

```kotlin
include(":example")
project(":example").projectDir = file("modules/example")
```

**3. 选择约定插件**

```kotlin
// 普通库模块
plugins { id("java-library-conventions") }

// 需要 @ConfigurationProperties 的库模块
plugins { id("spring-boot-library-conventions") }

// Spring Boot 可执行应用
plugins { id("spring-boot-app-conventions") }
```

**4. 声明依赖**

```kotlin
dependencies {
    // 对下游调用方公开的依赖用 api，仅内部使用的用 implementation
    api(project(":common-core"))
    implementation(libs.xxx)
}
```

---

## 构建约定

### 版本管理

所有外部依赖版本集中在 `gradle/libs.versions.toml`。由 Spring Boot BOM（`spring-boot-dependencies`）管理的依赖（如 lombok、commons-lang3、Jackson 等）**不写版本号**，BOM 自动对齐。

### 约定插件层级

```
java-library-conventions
        ▲
        └── spring-boot-library-conventions（增加 configuration-processor）
```

- `java-library-conventions` 供公共库和业务库使用。`spring-boot-library-conventions` 在此基础上增加配置元数据处理器，适用于包含 `@ConfigurationProperties` 的库。
- `spring-boot-app-conventions` 供 `:hazard-api` 使用，负责 Spring Boot 可执行打包，并配置基础依赖、Lombok、测试和配置元数据处理器。
- 已移除当前模块及其他插件均未引用的 `java-common-conventions`、`java-application-conventions`。
- Lombok 已在库和应用约定插件中统一引入，各模块无需单独声明。
- `annotationProcessor` 是独立的 Gradle 配置，不继承 `implementation(platform(...))` 的 BOM 版本约束，convention plugin 中已单独处理，各模块无需重复声明 `annotationProcessor(platform(...))`。
- `spring-boot-configuration-processor` 由增强库和应用约定插件统一管理，无需在模块中重复添加。
- 业务模块使用 Java 25 工具链。`build-logic` 使用运行 Gradle 的 JDK 编译，并固定 Java / Kotlin 字节码目标为 25，因此启动 Gradle 的 JDK 需要为 25 或更高版本。

### 构建优化

`gradle.properties` 中已启用：

```properties
org.gradle.caching=true              # 构建缓存
org.gradle.configuration-cache=true  # 配置缓存
org.gradle.parallel=true             # 并行构建
```

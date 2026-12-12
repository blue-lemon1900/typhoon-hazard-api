pluginManagement {
    includeBuild("build-logic")
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "typhoon-hazard-api"

// Commons modules (公共库模块)
include(":common-core")
project(":common-core").projectDir = file("commons/common-core")

include(":common-json")
project(":common-json").projectDir = file("commons/common-json")

include(":common-web")
project(":common-web").projectDir = file("commons/common-web")

include(":common-mybatis")
project(":common-mybatis").projectDir = file("commons/common-mybatis")



// Business modules (业务模块)
// include(":module-example")
// project(":module-example").projectDir = file("modules/module-example")

// Application modules (应用入口模块)
include(":hazard-api")
project(":hazard-api").projectDir = file("apps/hazard-api")

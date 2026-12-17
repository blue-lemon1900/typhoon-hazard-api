plugins {
    id("java-library-conventions")
}

description = "GeoJSON 要素构建与地理坐标处理"

dependencies {
    implementation(libs.geotools.geojson.core) {
        // GeoTools 使用 Jackson 3，版本统一由项目的 Spring Boot BOM 管理。
        exclude(group = "tools.jackson.core", module = "jackson-core")
        exclude(group = "tools.jackson.core", module = "jackson-databind")
    }
    implementation(libs.geotools.geotiff)
    implementation(libs.geotools.coverage)
    implementation(libs.geotools.render)
    implementation(libs.geotools.referencing)
    implementation(libs.jackson.databind)
}

# 公共 GIS 模块

`:common-gis` 通过 GeoTools 35.2 编码 [RFC 7946](https://www.rfc-editor.org/rfc/rfc7946) 点要素集合，并读取 GeoTIFF 栅格生成透明 PNG。GeoTools 和 JTS 在模块内部使用，业务层主要依赖 `GeoJsonFeatureCollection<T>`、`BoundingBox` 和 `HazardRasterRenderer`。

模块同时包含 GeoTIFF、Coverage、Referencing 和 Rendering 依赖。`HazardRasterRenderer` 可以将 Python 输出的单波段 GeoTIFF 按危险等级颜色分级转换为透明 PNG，PNG 的地理范围由接口返回的栅格元数据提供。

## 业务模块接入

若公开方法的返回值或参数包含 GIS 类型，在模块的 `build.gradle.kts` 中声明 `api(project(":common-gis"))`。仅内部使用时可声明 `implementation(project(":common-gis"))`。

```java
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;

import java.math.BigDecimal;
import java.util.List;

record Station(@JsonIgnore String id, @JsonIgnore BigDecimal longitude,
               @JsonIgnore BigDecimal latitude, String name, Double hazardIndex) {}

GeoJsonFeatureCollection<Station> toMap(List<Station> stations) {
    return GeoJsonFeatureCollection.points(stations, Station::id, Station::longitude, Station::latitude);
}
```

1. 调用方提供同一种 VO 的有序列表、字符串主键和经纬度提取方法。先过滤缺失坐标的行。输入须为 WGS84 经纬度，允许的经度范围为 [-180, 360]，纬度范围为 [-90, 90]。超过 180° 的经度减去 360°。
2. ID 和坐标分别进入要素的 `id` 和 `geometry`。使用 `@JsonIgnore` 避免它们在属性中重复出现。VO 其余可序列化字段构成 `properties`，请保留 `geometry` 作为几何列名。
3. 将结果直接放入 `R.ok(...)`。Jackson 3 在输出响应时调用 `GeoJsonFeatureCollectionSerializer`。该类把业务属性作为 JSON 节点交给 GeoTools，保留嵌套数组、时间、空值和项目的大整数处理规则。样式表达式用到的小数可使用 `Double`，项目的全局配置会将 `BigDecimal` 输出为字符串。

## GeoTools 编码与校验

- 使用 JTS 创建 SRID 4326 的二维点。通过 `SimpleFeatureTypeBuilder` 和 `SimpleFeatureBuilder` 构建带业务属性的要素，按输入顺序放入 `ListFeatureCollection`。
- `GeoJSONWriter.writeFeatureCollection` 写出完整集合，坐标最多保留六位小数。空列表也会生成 `{"type":"FeatureCollection","features":[]}`。每次响应使用独立的 writer，写完即关闭。
- `GeoJSONReader.parseFeatureCollection` 可读取标准 GeoJSON 集合。对于本项目的 HTTP 响应，取出 `data` 后再解析。读写往返测试见 `GeoJsonTest`。
- `BoundingBox.parse("170,-10,-170,10")` 按西、南、东、北解析视窗。边界经度范围为 [-180, 180]，可通过 `isCrossingAntimeridian()` 判断是否跨越 180° 经线。跨越时经度条件使用“≥ 西界或 ≤ 东界”。非法参数会抛出 `IllegalArgumentException`。

## 构建

GeoTools 版本在 `gradle/libs.versions.toml` 维护。`settings.gradle.kts` 将 GeoTools 及 jgridshift 的依赖解析限定在 [OSGeo 发布仓库](https://repo.osgeo.org/repository/release/)。GeoTools 上游将 `gt-geojson-core` 归在 `unsupported` 模块组。升级时应复查 Jackson 兼容性，并运行以下验证。

```shell
./gradlew :common-gis:test :module-example:test :hazard-api:build
./gradlew :hazard-api:dependencyInsight --configuration runtimeClasspath --dependency jackson-databind
```

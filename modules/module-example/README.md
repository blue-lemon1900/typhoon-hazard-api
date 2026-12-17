# 台风查询接口

查询接口统一使用 GET 和 `R<T>`，成功时 `code` 为 200。台风列表分页返回 `data.total` 和 `data.rows`。两条轨迹接口和站点地图接口在 `data` 中返回 GeoJSON FeatureCollection，无匹配记录时 `data.features` 为空数组。GeoTIFF 测试接口使用 POST 并直接返回 `image/tiff` 二进制文件。

| 请求示例 | 结果与排序 |
| --- | --- |
| `/typhoon/list?year=2025&landed=true&pageNum=1&pageSize=50` | 每场台风一条，按年份、中央气象台记录 ID 降序排列 |
| `/typhoon/{typhoonId}/observations` | 全部实测点，按实测时间升序排列，含各级风圈 |
| `/typhoon/observations/{observationId}/forecasts` | 该实测点对应的预报点，按机构、起报时间、预报时效升序排列 |
| `/typhoon/{typhoonId}/station-impacts/geojson?bbox=115,20,125,32` | 按站点 ID 升序返回可定位站点，不分页。省略 `bbox` 时返回全部可定位站点 |

1. 列表的 `year` 和 `landed` 均可省略。年份取 `list_year`，范围为 1000 到 9999。`landed=true` 表示有登陆记录，`false` 表示无登陆记录。台风列表的 `pageNum` 从 1 开始，`pageSize` 范围为 1 到 1000，默认 50。
2. 将列表行的 `id` 原样传入 `typhoonId`，将实测点的 `feature.id` 原样传入 `observationId`。两者都是字符串主键，可为 UUID 或雪花 ID。`nmcId` 和 `nmcPointId` 仅用于标识来源数据。
3. 轨迹接口由原先的 `data[]` 改为 `data.features[]`。点坐标位于 `feature.geometry.coordinates`，顺序为经度、纬度。气压、风速等业务数据位于 `feature.properties`。实测点的 `properties.windRadii` 数组包含风圈等级和东北、东南、西南、西北四象限半径（千米）。无分级风圈记录时返回空数组。绘制预报线时按属性中的 `agency` 和 `baseTime` 分组，每组按 `leadHours` 顺序连线。
4. 站点地图使用站点主键作为 `feature.id`，属性仅含 `stationCode`、`stationName`、`hazardIndex`、`hazardIndexNormalized`、`hazardLevel`、`maxWindLevel` 和 `minDistanceKm`。地图坐标和危险性指数等指标使用 JSON 数字。`bbox` 按西、南、东、北排列，支持跨 180° 经线的范围。详见 [公共 GIS 模块](../../commons/common-gis/README.md)。
5. 批量生成危险图和前端接口见 [危险性图接口文档](../../docs/hazard-map-api.md)。危险性 GeoTIFF 手动测试方法位于 `src/test/java`，它调用 Python 服务并将结果渲染为 PNG。运行方式和参数详见 [危险图 GeoTIFF 测试](HAZARD_GEOTIFF_TEST.md)。

台风列表中的单条示例数据如下。`status` 为 0 表示进行中，1 表示已结束。一次或多次登陆均只占一行。

```json
{
  "id": "1920000000000000001",
  "listYear": 2025,
  "nmcId": 12345,
  "nameZh": "示例台风",
  "nameEn": "Example",
  "sourceCode": "2501",
  "secondaryCode": null,
  "auxiliaryNo": null,
  "nameMeaning": null,
  "status": 1,
  "landed": true,
  "landfallCount": 2,
  "firstLandfallAt": "2025-07-12T00:00:00Z"
}
```

## 查询职责

每个 Controller 只注入本业务的 Service 接口，Service 实现只依赖对应的 Mapper。

| 查询内容 | Controller | Service 接口 | Service 实现 |
| --- | --- | --- | --- |
| 台风列表和登陆概况 | `TyphoonListController` | `TyphoonListService` | `TyphoonListServiceImpl` |
| 实测轨迹和风圈 | `TyphoonObservationController` | `TyphoonObservationService` | `TyphoonObservationServiceImpl` |
| 预报轨迹 | `TyphoonForecastController` | `TyphoonForecastService` | `TyphoonForecastServiceImpl` |
| 站点影响 | `TyphoonStationImpactController` | `TyphoonStationImpactService` | `TyphoonStationImpactServiceImpl` |

## 数据表映射

按 `sql/DDL.sql` 映射 7 张表，沿用 RuoYi 的 `domain`、`mapper` 分包方式，包名沿用模块已有的 `org.lemon.model.example`。

| 表 | 实体 | Mapper |
| --- | --- | --- |
| typhoon.typhoon_list | TyphoonList | TyphoonListMapper |
| typhoon.typhoon_observation | TyphoonObservation | TyphoonObservationMapper |
| typhoon.typhoon_forecast | TyphoonForecast | TyphoonForecastMapper |
| typhoon.typhoon_wind_radius | TyphoonWindRadius | TyphoonWindRadiusMapper |
| typhoon.station | Station | StationMapper |
| typhoon.typhoon_landfall | TyphoonLandfall | TyphoonLandfallMapper |
| typhoon.typhoon_station_impact | TyphoonStationImpact | TyphoonStationImpactMapper |

## 映射约定

- 实体使用 Lombok `@Data`、MyBatis-Plus `@TableName` 和 `@TableId`，实现 `Serializable`。表中没有公共审计列，因此不继承带审计字段的 `BaseEntity`。
- Mapper 使用 `BaseMapperPlus<实体, 实体>` 保留基础 CRUD。台风列表筛选条件放在 `domain.bo`，接口返回对象放在 `domain.vo`。
- 显式指定 `typhoon` schema，普通字段沿用项目开启的下划线转驼峰配置。`wind_7_*` 等含数字的列显式指定 `@TableField`。
- `varchar` 使用 `String`，保留站号前导零和 UUID。主键使用项目现有的 `ASSIGN_ID` 策略，未赋值时生成字符串雪花 ID，手动传入的 ID 保持不变。数据库 UUIDv7 默认值仍适用于直接执行并省略主键的 SQL。
- `numeric` 使用 `BigDecimal`，`smallint` 使用 `Short`，`bigint` 使用 `Long`，`integer` 使用 `Integer`。数值使用包装类型以保留空值语义。
- `timestamp with time zone` 使用 `OffsetDateTime`。PostgreSQL 保存时间点，查询时返回的偏移量可能与输入不同。
- `wind_radii` 使用原始 JSON 字符串，通过字段专用的 `JsonbStringTypeHandler` 以 JDBC `Types.OTHER` 写入 `jsonb`。读取仍为字符串，JSON 合法性由 PostgreSQL 检查。
- `geom` 使用 PostgreSQL/PostGIS 返回的十六进制 EWKB 字符串，通过 `StringTypeHandler` 读取。插入、更新策略均为 `NEVER`，由数据库根据经纬度计算。更新经纬度后重新查询可获得新的 `geom`。
- `Station.status` 和 `TyphoonStationImpact.calculatedAt` 未赋值时省略插入列，保留数据库默认值。插入后重新查询可获得这些默认值。
- CHECK、UNIQUE 等约束继续由数据库执行。关联字段保留为 ID，不自动加载关联对象。更新时沿用项目的 `NOT_NULL` 策略，如需清空可空列，可使用更新 Wrapper 显式设置为 `null`。

## 服务接入

服务入口 `:hazard-api` 已引入 `:module-example` 和 PostgreSQL JDBC 驱动。`mybatis-plus.mapperPackage` 的 `org.lemon.**.mapper` 覆盖当前模块，公共 MyBatis 配置使用该属性执行 `@MapperScan`。

可直接注入相应 Mapper，使用 `insert`、`selectById`、`updateById`、`deleteById` 等方法。

## Mapper XML

每个 Mapper 在 `src/main/resources/mapper/example/` 下有同名 XML，`namespace` 对应 Mapper 接口的全限定名。MyBatis-Plus 3.5.19 默认使用 `classpath*:/mapper/**/*.xml` 扫描，覆盖当前资源路径，无需额外修改配置。若服务入口覆盖了 `mybatis-plus.mapper-locations`，需确保仍包含此路径。

每个 XML 提供完整的 `BaseResultMap` 和 `Base_Column_List`，未重复定义 MyBatis-Plus 自带的 CRUD 语句。自定义查询可以按下面的方式写入对应 XML，并在 Mapper 接口添加同名方法。此处以 `StationMapper` 为例。

```java
List<Station> selectByProvince(@Param("province") String province);
```

```xml
<select id="selectByProvince" resultMap="BaseResultMap">
    SELECT <include refid="Base_Column_List"/>
    FROM typhoon.station
    WHERE province = #{province}
</select>
```

手写 SQL 注意以下事项。

- 使用 `BaseResultMap` 可保留 `wind_7_*` 等特殊列名和 JSONB 的处理规则。实体字段注解中的 TypeHandler 不会自动应用到任意 XML 查询。
- 手写 `INSERT`、`UPDATE` 也应排除 `geom` 生成列，实体的 `FieldStrategy.NEVER` 只控制 MyBatis-Plus 生成的 SQL。
- 写入 JSONB 时可使用 `#{windRadii,jdbcType=OTHER,typeHandler=org.lemon.model.example.handler.JsonbStringTypeHandler}`。参数若通过 `@Param("entity")` 命名，对应属性路径改为 `entity.windRadii`。
- 空间函数若返回 WKT 或 GeoJSON，宜通过单独属性或查询结果对象接收，保持实体 `geom` 的 HEXEWKB 格式约定。

## PostGIS 映射排查

当前 DDL 的 PostGIS 类型是四张表中的 `geometry(Point, 4326)`，均为数据库生成列，位置由 `longitude`、`latitude` 决定。`jsonb` 属于 PostgreSQL 内置类型。

实体的 `geom` 继续按字符串读取。PostGIS 官方规定 geometry 的规范文本输出为 HEXEWKB，当前 PostgreSQL JDBC 驱动的 `getString` 可读取该文本，现有 `StringTypeHandler` 使用此方式。地图查询在 `common-gis` 内部用经纬度构造 JTS 点，再通过 GeoTools 的 `GeoJSONWriter` 输出要素集合。接口不返回数据库的 `geom` 列。

若后续需要直接处理数据库的空间列，可按用途选型。

| 用途 | 可选库与接入方式 |
| --- | --- |
| 使用 `Point`、`Geometry`，在 Java 中解析或进行平面空间计算 | `org.locationtech.jts:jts-core`，通过自定义 MyBatis TypeHandler 使用 `WKBReader` 解析 EWKB，并保留 SRID |
| 使用 PostGIS JDBC 的 `PGgeometry` 等类型 | `net.postgis:postgis-jdbc`，按该库要求配置 JDBC 类型注册并接入 MyBatis TypeHandler |
| 距离、范围、相交等计算在数据库完成 | 在 Mapper XML 中调用 PostGIS 函数，返回数值、布尔值或文本，无需 Java 空间计算库 |

JTS 类型本身不会自动建立 MyBatis 映射。JTS 的普通距离计算使用平面坐标，直接对 SRID 4326 的经纬度计算不会得到米或千米。数据库中的 `geometry` 距离也以坐标系单位计算，涉及实际距离时需根据业务选择 geography 或合适的投影。DDL 允许超过 180 度的来源经度，转换前需明确经度规范化规则。

核查参考了 [PostGIS geometry 数据类型说明](https://postgis.net/docs/using_postgis_dbmanagement.html#RefObject)、[JTS WKBReader 文档](https://locationtech.github.io/jts/javadoc/org/locationtech/jts/io/WKBReader.html)，以及本地 PostgreSQL JDBC 42.7.10 和 MyBatis-Plus 3.5.19 源码。

## 验证

```shell
./gradlew :common-gis:build :module-example:build :hazard-api:build
./gradlew :module-example:dependencies --configuration testRuntimeClasspath
```

单元测试验证映射元数据、生成的 CRUD SQL、默认值省略策略、生成列只读策略、JSONB 的 JDBC 参数处理，以及 7 个 XML 的默认扫描和完整字段映射。接口测试使用 MockMvc 和 PostgreSQL 兼容模式的 H2 内存库执行查询，无需连接开发数据库。测试库未启用 PostGIS。

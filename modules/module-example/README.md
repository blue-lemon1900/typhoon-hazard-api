# 数据表映射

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
- Mapper 使用 `BaseMapperPlus<实体, 实体>`，与参考项目中直接返回实体的 Mapper 保持一致。本次只提供持久化映射，未添加 BO、VO、Service 和 Controller。
- 显式指定 `typhoon` schema，普通字段沿用项目开启的下划线转驼峰配置。`wind_7_*` 等含数字的列显式指定 `@TableField`。
- `varchar` 使用 `String`，保留站号前导零和 UUID。主键使用项目现有的 `ASSIGN_ID` 策略，未赋值时生成字符串雪花 ID，手动传入的 ID 保持不变。数据库 UUIDv7 默认值仍适用于直接执行并省略主键的 SQL。
- `numeric` 使用 `BigDecimal`，`smallint` 使用 `Short`，`bigint` 使用 `Long`，`integer` 使用 `Integer`。数值使用包装类型以保留空值语义。
- `timestamp with time zone` 使用 `OffsetDateTime`。PostgreSQL 保存时间点，查询时返回的偏移量可能与输入不同。
- `wind_radii` 使用原始 JSON 字符串，通过字段专用的 `JsonbStringTypeHandler` 以 JDBC `Types.OTHER` 写入 `jsonb`。读取仍为字符串，JSON 合法性由 PostgreSQL 检查。
- `geom` 使用 PostgreSQL/PostGIS 返回的十六进制 EWKB 字符串，通过 `StringTypeHandler` 读取。插入、更新策略均为 `NEVER`，由数据库根据经纬度计算。更新经纬度后重新查询可获得新的 `geom`。
- `Station.status` 和 `TyphoonStationImpact.calculatedAt` 未赋值时省略插入列，保留数据库默认值。插入后重新查询可获得这些默认值。
- CHECK、UNIQUE 等约束继续由数据库执行。关联字段保留为 ID，不自动加载关联对象。更新时沿用项目的 `NOT_NULL` 策略，如需清空可空列，可使用更新 Wrapper 显式设置为 `null`。

## 后续接入

服务入口引入 `project(":module-example")` 并配置数据源后，将 `mybatis-plus.mapperPackage` 设置为 `org.lemon.model.example.mapper`，或将该包加入已有扫描配置。公共 MyBatis 配置已经使用该属性执行 `@MapperScan`。本次未调整服务入口及数据库连接配置。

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

目前仅将 `geom` 读取为字符串，Java 端无需额外添加 PostGIS 或 JTS 依赖。PostGIS 官方规定 geometry 的规范文本输出为 HEXEWKB，当前 PostgreSQL JDBC 驱动的 `getString` 可读取该文本，现有 `StringTypeHandler` 使用此方式。仍需要在运行应用的数据源模块声明 `org.postgresql:postgresql` JDBC 驱动，项目当前尚未声明，数据库接入时应补充。

若后续需要 Java 空间对象，可按用途选型。

| 用途 | 可选库与接入方式 |
| --- | --- |
| 使用 `Point`、`Geometry`，在 Java 中解析或进行平面空间计算 | `org.locationtech.jts:jts-core`，通过自定义 MyBatis TypeHandler 使用 `WKBReader` 解析 EWKB，并保留 SRID |
| 使用 PostGIS JDBC 的 `PGgeometry` 等类型 | `net.postgis:postgis-jdbc`，按该库要求配置 JDBC 类型注册并接入 MyBatis TypeHandler |
| 距离、范围、相交等计算在数据库完成 | 在 Mapper XML 中调用 PostGIS 函数，返回数值、布尔值或文本，无需 Java 空间计算库 |

JTS 类型本身不会自动建立 MyBatis 映射。JTS 的普通距离计算使用平面坐标，直接对 SRID 4326 的经纬度计算不会得到米或千米。数据库中的 `geometry` 距离也以坐标系单位计算，涉及实际距离时需根据业务选择 geography 或合适的投影。DDL 允许超过 180 度的来源经度，转换前需明确经度规范化规则。

本次保留已有字符串映射，未新增空间库、JDBC 驱动或数据库连接配置。验证覆盖 XML 解析和 SQL 生成，尚未连接真实 PostGIS 数据库执行查询。

核查参考了 [PostGIS geometry 数据类型说明](https://postgis.net/docs/using_postgis_dbmanagement.html#RefObject)、[JTS WKBReader 文档](https://locationtech.github.io/jts/javadoc/org/locationtech/jts/io/WKBReader.html)，以及本地 PostgreSQL JDBC 42.7.10 和 MyBatis-Plus 3.5.19 源码。

## 验证

```shell
./gradlew :module-example:build
./gradlew :module-example:dependencies --configuration compileClasspath
```

单元测试验证映射元数据、生成的 CRUD SQL、默认值省略策略、生成列只读策略、JSONB 的 JDBC 参数处理，以及 7 个 XML 的默认扫描、完整字段映射和自定义查询 SQL 生成，无需连接数据库。

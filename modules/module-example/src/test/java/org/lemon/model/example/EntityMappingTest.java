package org.lemon.model.example;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ResultMapping;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.OffsetDateTimeTypeHandler;
import org.apache.ibatis.type.StringTypeHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.lemon.model.example.domain.Station;
import org.lemon.model.example.domain.TyphoonForecast;
import org.lemon.model.example.domain.TyphoonLandfall;
import org.lemon.model.example.domain.TyphoonList;
import org.lemon.model.example.domain.TyphoonObservation;
import org.lemon.model.example.domain.TyphoonStationImpact;
import org.lemon.model.example.domain.TyphoonWindRadius;
import org.lemon.model.example.handler.JsonbStringTypeHandler;
import org.lemon.model.example.mapper.StationMapper;
import org.lemon.model.example.mapper.TyphoonForecastMapper;
import org.lemon.model.example.mapper.TyphoonLandfallMapper;
import org.lemon.model.example.mapper.TyphoonListMapper;
import org.lemon.model.example.mapper.TyphoonObservationMapper;
import org.lemon.model.example.mapper.TyphoonStationImpactMapper;
import org.lemon.model.example.mapper.TyphoonWindRadiusMapper;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class EntityMappingTest {

    private static final MybatisConfiguration CONFIGURATION = new MybatisConfiguration();

    record Mapping(Class<?> entity, Class<?> mapper, String table, String columns) {
        @Override
        public String toString() {
            return table;
        }
    }

    static Stream<Mapping> mappings() {
        return Stream.of(
            new Mapping(TyphoonList.class, TyphoonListMapper.class, "typhoon_list",
                "id list_year nmc_id name_en name_zh source_code secondary_code auxiliary_no name_meaning status"),
            new Mapping(TyphoonObservation.class, TyphoonObservationMapper.class, "typhoon_observation",
                "id typhoon_id nmc_point_id observed_at longitude latitude intensity pressure_hpa wind_speed_ms "
                    + "move_direction move_speed_kmh wind_radii geom"),
            new Mapping(TyphoonForecast.class, TyphoonForecastMapper.class, "typhoon_forecast",
                "id typhoon_id observation_id agency base_time lead_hours valid_time longitude latitude intensity "
                    + "pressure_hpa wind_speed_ms geom"),
            new Mapping(TyphoonWindRadius.class, TyphoonWindRadiusMapper.class, "typhoon_wind_radius",
                "id typhoon_id observation_id wind_code wind_level radius_ne_km radius_se_km radius_sw_km radius_nw_km"),
            new Mapping(Station.class, StationMapper.class, "station",
                "id station_code station_name longitude latitude province city county elevation_m station_type status geom"),
            new Mapping(TyphoonLandfall.class, TyphoonLandfallMapper.class, "typhoon_landfall",
                "id typhoon_id landfall_order landfall_at longitude latitude province city county location_name "
                    + "intensity pressure_hpa wind_speed_ms source_name source_description geom"),
            new Mapping(TyphoonStationImpact.class, TyphoonStationImpactMapper.class, "typhoon_station_impact",
                "id typhoon_id station_id min_distance_km closest_at closest_longitude closest_latitude "
                    + "closest_intensity closest_pressure_hpa closest_wind_speed_ms closest_move_speed_kmh max_wind_level "
                    + "wind_7_duration_h wind_10_duration_h wind_12_duration_h wind_7_first_at wind_7_last_at "
                    + "wind_10_first_at wind_10_last_at wind_12_first_at wind_12_last_at estimated_max_wind_speed_ms "
                    + "estimated_max_wind_at estimated_min_pressure_hpa estimated_min_pressure_at hazard_index hazard_index_normalized "
                    + "hazard_level observation_count wind_radius_point_count calculation_version calculated_at")
        );
    }

    @BeforeAll
    static void initializeMappers() {
        CONFIGURATION.setMapUnderscoreToCamelCase(true);
        mappings().forEach(mapping -> CONFIGURATION.addMapper(mapping.mapper()));
    }

    @ParameterizedTest
    @MethodSource("mappings")
    void mapsEveryColumnWithoutAddingAuditColumns(Mapping mapping) {
        TableInfo table = TableInfoHelper.getTableInfo(mapping.entity());
        assertEquals("typhoon." + mapping.table(), table.getTableName());
        assertEquals("id", table.getKeyColumn());
        assertEquals(String.class, table.getKeyType());
        assertEquals(IdType.ASSIGN_ID, table.getIdType());
        assertTrue(Serializable.class.isAssignableFrom(mapping.entity()));
        assertFalse(table.isWithLogicDelete());
        Set<String> columns = table.getFieldList().stream().map(TableFieldInfo::getColumn)
            .collect(Collectors.toCollection(HashSet::new));
        assertEquals(table.getFieldList().size(), columns.size());
        columns.add(table.getKeyColumn());
        assertEquals(Set.of(mapping.columns().split(" ")), columns);
        assertNotNull(CONFIGURATION.getResultMap(table.getResultMap()));
    }

    @ParameterizedTest
    @MethodSource("mappings")
    void generatesCrudSqlAndKeepsGeometryReadOnly(Mapping mapping) throws Exception {
        Object entity = populatedEntity(mapping.entity());
        String insert = sql(mapping.mapper(), "insert", entity).getSql();
        String update = sql(mapping.mapper(), "updateById", Map.of("et", entity)).getSql();
        String select = sql(mapping.mapper(), "selectById", "test-id").getSql();
        String delete = sql(mapping.mapper(), "deleteById", Map.of("id", "test-id", "useFill", false)).getSql();
        assertTrue(insert.contains("INSERT INTO typhoon." + mapping.table()));
        assertTrue(update.contains("UPDATE typhoon." + mapping.table()));
        assertTrue(select.contains("FROM typhoon." + mapping.table()));
        assertTrue(delete.contains("DELETE FROM typhoon." + mapping.table()));
        assertTrue(update.contains("WHERE id=?"));
        assertFalse(insert.matches("(?s).*\\bgeom\\b.*"));
        assertFalse(update.matches("(?s).*\\bgeom\\b.*"));
        for (String column : mapping.columns().split(" ")) {
            if (!column.equals("geom")) {
                assertTrue(insert.contains(column), column);
                assertTrue(update.contains(column), column);
            }
        }
        if (Arrays.asList(mapping.columns().split(" ")).contains("geom")) {
            assertTrue(select.contains("geom"));
            TableFieldInfo geometry = field(mapping.entity(), "geom");
            assertEquals(FieldStrategy.NEVER, geometry.getInsertStrategy());
            assertEquals(FieldStrategy.NEVER, geometry.getUpdateStrategy());
            assertInstanceOf(StringTypeHandler.class, result(mapping.entity(), "geom").getTypeHandler());
        }
    }

    @Test
    void preservesDatabaseDefaultsOnInsert() {
        Station station = new Station();
        station.setId("manual-uuid");
        station.setStationCode("00001");
        String stationSql = sql(StationMapper.class, "insert", station).getSql();
        assertFalse(stationSql.contains("status"));
        assertEquals("00001", station.getStationCode());
        station.setStatus((short) 0);
        assertTrue(sql(StationMapper.class, "insert", station).getSql().contains("status"));

        TyphoonStationImpact impact = new TyphoonStationImpact();
        impact.setId("test-id");
        assertFalse(sql(TyphoonStationImpactMapper.class, "insert", impact)
            .getSql().contains("calculated_at"));
        impact.setCalculatedAt(OffsetDateTime.parse("2026-12-14T10:00:00+08:00"));
        assertTrue(sql(TyphoonStationImpactMapper.class, "insert", impact)
            .getSql().contains("calculated_at"));
    }

    @Test
    void usesJsonbHandlerForReadsAndWrites() {
        ResultMapping result = result(TyphoonObservation.class, "windRadii");
        assertEquals(JdbcType.OTHER, result.getJdbcType());
        assertInstanceOf(JsonbStringTypeHandler.class, result.getTypeHandler());
        TyphoonObservation observation = new TyphoonObservation();
        observation.setId("test-id");
        observation.setWindRadii("{\"30KTS\":[100,90,80,70]}");
        for (String operation : List.of("insert", "updateById")) {
            Object parameters = operation.equals("insert") ? observation : Map.of("et", observation);
            BoundSql bound = sql(TyphoonObservationMapper.class, operation, parameters);
            var parameter = bound.getParameterMappings().stream()
                .filter(item -> item.getProperty().endsWith("windRadii")).findFirst().orElseThrow();
            assertInstanceOf(JsonbStringTypeHandler.class, parameter.getTypeHandler());
            assertEquals(JdbcType.OTHER, parameter.getJdbcType());
        }
    }

    @ParameterizedTest
    @MethodSource("mappings")
    void usesOffsetDateTimeHandlerForTimeColumns(Mapping mapping) {
        TableInfoHelper.getTableInfo(mapping.entity()).getFieldList().stream()
            .filter(item -> item.getPropertyType() == OffsetDateTime.class)
            .forEach(item -> assertInstanceOf(OffsetDateTimeTypeHandler.class,
                result(mapping.entity(), item.getProperty()).getTypeHandler()));
    }

    private static BoundSql sql(Class<?> mapper, String operation, Object parameters) {
        return CONFIGURATION.getMappedStatement(mapper.getName() + "." + operation).getBoundSql(parameters);
    }

    private static TableFieldInfo field(Class<?> entity, String property) {
        return TableInfoHelper.getTableInfo(entity).getFieldList().stream()
            .filter(item -> item.getProperty().equals(property)).findFirst().orElseThrow();
    }

    private static ResultMapping result(Class<?> entity, String property) {
        return CONFIGURATION.getResultMap(TableInfoHelper.getTableInfo(entity).getResultMap())
            .getResultMappings().stream().filter(item -> item.getProperty().equals(property)).findFirst().orElseThrow();
    }

    private static Object populatedEntity(Class<?> type) throws Exception {
        Object entity = type.getConstructor().newInstance();
        for (var field : type.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            Object value = switch (field.getType().getSimpleName()) {
                case "String" -> "test-value";
                case "BigDecimal" -> new BigDecimal("12.345");
                case "OffsetDateTime" -> OffsetDateTime.parse("2026-12-14T10:00:00+08:00");
                case "Short" -> Short.valueOf((short) 1);
                case "Long" -> Long.valueOf(1);
                case "Integer" -> Integer.valueOf(1);
                default -> throw new IllegalArgumentException("Unexpected field type " + field.getType());
            };
            field.setAccessible(true);
            field.set(entity, value);
        }
        return entity;
    }
}

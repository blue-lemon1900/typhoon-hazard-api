package org.lemon.model.example;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusProperties;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.StringTypeHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.lemon.model.example.handler.JsonbStringTypeHandler;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class MapperXmlTest {

    private static final MybatisConfiguration CONFIGURATION = new MybatisConfiguration();

    static Stream<EntityMappingTest.Mapping> mappings() {
        return EntityMappingTest.mappings();
    }

    @BeforeAll
    static void loadXmlUsingDefaultLocations() throws Exception {
        var resources = new MybatisPlusProperties().resolveMapperLocations();
        var moduleResources = Arrays.stream(resources)
            .filter(resource -> resource.toString().contains("mapper/example/"))
            .toList();
        assertEquals(7, moduleResources.size());
        for (var resource : moduleResources) {
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, CONFIGURATION, resource.toString(),
                    CONFIGURATION.getSqlFragments()).parse();
            }
        }
    }

    @ParameterizedTest
    @MethodSource("mappings")
    void mapsAllColumnsAndJavaTypes(EntityMappingTest.Mapping mapping) throws Exception {
        var resultMap = CONFIGURATION.getResultMap(mapping.mapper().getName() + ".BaseResultMap");
        assertEquals(mapping.entity(), resultMap.getType());
        assertEquals(Boolean.FALSE, resultMap.getAutoMapping());
        assertEquals(Set.of(mapping.columns().split(" ")), resultMap.getResultMappings().stream()
            .map(item -> item.getColumn()).collect(Collectors.toSet()));
        assertEquals(mapping.columns().split(" ").length, resultMap.getResultMappings().size());
        assertEquals("id", resultMap.getIdResultMappings().getFirst().getProperty());
        for (var result : resultMap.getResultMappings()) {
            assertEquals(mapping.entity().getDeclaredField(result.getProperty()).getType(), result.getJavaType());
            if (result.getColumn().equals("geom")) {
                assertEquals(JdbcType.OTHER, result.getJdbcType());
                assertInstanceOf(StringTypeHandler.class, result.getTypeHandler());
            }
            if (result.getColumn().equals("wind_radii")) {
                assertEquals(JdbcType.OTHER, result.getJdbcType());
                assertInstanceOf(JsonbStringTypeHandler.class, result.getTypeHandler());
            }
        }
    }

    @ParameterizedTest
    @MethodSource("mappings")
    void supportsCustomSelectWithSharedColumnsAndResultMap(EntityMappingTest.Mapping mapping) {
        String namespace = mapping.mapper().getName();
        String testXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
                "https://mybatis.org/dtd/mybatis-3-mapper.dtd">
            <mapper namespace="%s">
                <select id="mappingTestSelect" resultMap="BaseResultMap">
                    SELECT <include refid="Base_Column_List"/>
                    FROM typhoon.%s WHERE id = #{id}
                </select>
            </mapper>
            """.formatted(namespace, mapping.table());
        new XMLMapperBuilder(new ByteArrayInputStream(testXml.getBytes(StandardCharsets.UTF_8)),
            CONFIGURATION, namespace + ".test.xml",
            CONFIGURATION.getSqlFragments()).parse();
        var statement = CONFIGURATION.getMappedStatement(namespace + ".mappingTestSelect");
        var bound = statement.getBoundSql(Map.of("id", "test-id"));
        String sql = bound.getSql().replaceAll("\\s+", " ").trim();
        assertEquals("SELECT " + String.join(", ", mapping.columns().split(" "))
            + " FROM typhoon." + mapping.table() + " WHERE id = ?", sql);
        assertEquals(namespace + ".BaseResultMap", statement.getResultMaps().getFirst().getId());
        assertEquals("id", bound.getParameterMappings().getFirst().getProperty());
        assertTrue(CONFIGURATION.hasStatement(namespace + ".selectById"));
        assertTrue(CONFIGURATION.hasStatement(namespace + ".insert"));
    }

    @Test
    void keepsDefaultMapperScanPattern() {
        assertArrayEquals(new String[]{"classpath*:/mapper/**/*.xml"}, new MybatisPlusProperties().getMapperLocations());
    }
}

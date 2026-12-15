package org.lemon.model.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.spring.MybatisSqlSessionFactoryBean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.lemon.common.json.config.JacksonConfig;
import org.lemon.common.mybatis.config.MybatisPlusConfig;
import org.lemon.model.example.controller.TyphoonForecastController;
import org.lemon.model.example.controller.TyphoonListController;
import org.lemon.model.example.controller.TyphoonObservationController;
import org.lemon.model.example.controller.TyphoonStationImpactController;
import org.lemon.model.example.mapper.TyphoonForecastMapper;
import org.lemon.model.example.mapper.TyphoonListMapper;
import org.lemon.model.example.mapper.TyphoonObservationMapper;
import org.lemon.model.example.mapper.TyphoonStationImpactMapper;
import org.lemon.model.example.service.impl.TyphoonForecastServiceImpl;
import org.lemon.model.example.service.impl.TyphoonListServiceImpl;
import org.lemon.model.example.service.impl.TyphoonObservationServiceImpl;
import org.lemon.model.example.service.impl.TyphoonStationImpactServiceImpl;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TyphoonQueryApiTest {

    private static final SingleConnectionDataSource DB =
        new SingleConnectionDataSource("jdbc:h2:mem:typhoon;MODE=PostgreSQL", true);
    private static MockMvc mvc;

    @BeforeAll
    static void setUp() throws Exception {
        new ResourceDatabasePopulator(new ClassPathResource("typhoon-query.sql")).execute(DB);
        var factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(DB);
        factory.setConfiguration(new MybatisConfiguration());
        factory.setPlugins(new MybatisPlusConfig().mybatisPlusInterceptor());
        factory.setMapperLocations(new PathMatchingResourcePatternResolver()
            .getResources("classpath*:mapper/example/*Mapper.xml"));
        var session = new SqlSessionTemplate(factory.getObject());
        var listService = new TyphoonListServiceImpl(session.getMapper(TyphoonListMapper.class));
        var observationService = new TyphoonObservationServiceImpl(session.getMapper(TyphoonObservationMapper.class));
        var forecastService = new TyphoonForecastServiceImpl(session.getMapper(TyphoonForecastMapper.class));
        var impactService = new TyphoonStationImpactServiceImpl(session.getMapper(TyphoonStationImpactMapper.class));
        var json = JsonMapper.builder().addModule(new JacksonConfig().registerJavaTimeModule()).build();
        mvc = MockMvcBuilders.standaloneSetup(
            new TyphoonListController(listService),
            new TyphoonObservationController(observationService),
            new TyphoonForecastController(forecastService),
            new TyphoonStationImpactController(impactService)
        ).setMessageConverters(new JacksonJsonHttpMessageConverter(json)).build();
    }

    @AfterAll
    static void tearDown() {
        DB.destroy();
    }

    @Test
    void filtersLandfallIndependentlyOfStatusAndCountsEachTyphoonOnce() throws Exception {
        mvc.perform(get("/typhoon/list?year=2025&landed=true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.total").value(1))
            .andExpect(jsonPath("$.data.rows[*].id", contains("a")))
            .andExpect(jsonPath("$.data.rows[0].landed").value(true))
            .andExpect(jsonPath("$.data.rows[0].landfallCount").value(2))
            .andExpect(jsonPath("$.data.rows[0].firstLandfallAt").exists());
        mvc.perform(get("/typhoon/list?landed=false"))
            .andExpect(jsonPath("$.data.rows[*].id", contains("b")))
            .andExpect(jsonPath("$.data.rows[0].landed").value(false))
            .andExpect(jsonPath("$.data.rows[0].landfallCount").value(0));
        mvc.perform(get("/typhoon/list?pageSize=1&pageNum=2"))
            .andExpect(jsonPath("$.data.total").value(3))
            .andExpect(jsonPath("$.data.rows[*].id", contains("b")));
    }

    @Test
    void rejectsInvalidYear() throws Exception {
        mvc.perform(get("/typhoon/list?year=999")).andExpect(status().isBadRequest());
    }

    @Test
    void groupsWindRadiiWithoutDroppingObservations() throws Exception {
        mvc.perform(get("/typhoon/a/observations"))
            .andExpect(jsonPath("$.data.type").value("FeatureCollection"))
            .andExpect(jsonPath("$.data.features[0].type").value("Feature"))
            .andExpect(jsonPath("$.data.features[0].geometry.type").value("Point"))
            .andExpect(jsonPath("$.data.features[0].geometry.coordinates", contains(-178.75, 25.75)))
            .andExpect(jsonPath("$.data.features[0].properties.id").doesNotHaveJsonPath())
            .andExpect(jsonPath("$.data.features[0].properties.longitude").doesNotHaveJsonPath())
            .andExpect(jsonPath("$.data.features[0].properties.windSpeedMs").isNumber())
            .andExpect(jsonPath("$.data.features[0].properties.observedAt").isString())
            .andExpect(jsonPath("$.data.features[0].properties.nmcPointId").value("1920000000000000101"))
            .andExpect(jsonPath("$.data.features[1].properties.nmcPointId").isNumber())
            .andExpect(jsonPath("$.data.features[*].id", contains("p2", "p1")))
            .andExpect(jsonPath("$.data.features[0].properties.typhoonId").value("a"))
            .andExpect(jsonPath("$.data.features[0].properties.windRadii[*].windLevel", contains(7, 10)))
            .andExpect(jsonPath("$.data.features[0].properties.windRadii[0].radiusNeKm").value(200))
            .andExpect(jsonPath("$.data.features[1].properties.windRadii", hasSize(0)));
    }

    @Test
    void returnsOnlyForecastsForTheRequestedObservationInRunOrder() throws Exception {
        mvc.perform(get("/typhoon/observations/p2/forecasts"))
            .andExpect(jsonPath("$.data.type").value("FeatureCollection"))
            .andExpect(jsonPath("$.data.features[0].geometry.coordinates", contains(122.125, 25.5)))
            .andExpect(jsonPath("$.data.features[0].properties.observationId").value("p2"))
            .andExpect(jsonPath("$.data.features[*].id", contains("f3", "f2", "f1")))
            .andExpect(jsonPath("$.data.features[*].properties.leadHours", contains(6, 12, 6)));
        mvc.perform(get("/typhoon/observations/unknown/forecasts"))
            .andExpect(jsonPath("$.data.type").value("FeatureCollection"))
            .andExpect(jsonPath("$.data.features", hasSize(0)));
    }

    @Test
    void noLongerExposesStationImpactPagination() throws Exception {
        mvc.perform(get("/typhoon/a/station-impacts")).andExpect(status().isNotFound());
    }

    @Test
    void returnsOnlyLocatedStationsAndNumericMapProperties() throws Exception {
        mvc.perform(get("/typhoon/a/station-impacts/geojson"))
            .andExpect(jsonPath("$.data.type").value("FeatureCollection"))
            .andExpect(jsonPath("$.data.features[*].id", contains("s1")))
            .andExpect(jsonPath("$.data.features[0].geometry.coordinates", contains(120.125, 25.5)))
            .andExpect(jsonPath("$.data.features[0].properties.stationCode").value("001"))
            .andExpect(jsonPath("$.data.features[0].properties.hazardIndex").isNumber())
            .andExpect(jsonPath("$.data.features[0].properties.hazardIndex").value(5.25))
            .andExpect(jsonPath("$.data.features[0].properties.hazardIndexNormalized").isNumber())
            .andExpect(jsonPath("$.data.features[0].properties.hazardIndexNormalized").value(0.856231))
            .andExpect(jsonPath("$.data.features[0].properties.hazardLevel").value(3))
            .andExpect(jsonPath("$.data.features[0].properties.minDistanceKm").isNumber())
            .andExpect(jsonPath("$.data.features[0].properties.stationId").doesNotHaveJsonPath())
            .andExpect(jsonPath("$.data.features[0].properties.wind7DurationH").doesNotHaveJsonPath());
    }

    @Test
    void filtersMapAtBoundariesAndAcrossTheAntimeridian() throws Exception {
        String url = "/typhoon/b/station-impacts/geojson";
        mvc.perform(get(url).param("bbox", "120,25,120.125,25.5"))
            .andExpect(jsonPath("$.data.features[*].id", contains("s1")));
        mvc.perform(get(url).param("bbox", "170,-5,-170,5"))
            .andExpect(jsonPath("$.data.features[*].id", contains("s3", "s4")))
            .andExpect(jsonPath("$.data.features[1].geometry.coordinates[0]").isNumber())
            .andExpect(jsonPath("$.data.features[1].geometry.coordinates[0]").value(-175))
            .andExpect(jsonPath("$.data.features[1].geometry.coordinates[1]").value(-5))
            .andExpect(jsonPath("$.data.features[1].properties.hazardIndex").hasJsonPath())
            .andExpect(jsonPath("$.data.features[1].properties.hazardIndex").value(nullValue()))
            .andExpect(jsonPath("$.data.features[0].properties.hazardIndexNormalized").value(0.0))
            .andExpect(jsonPath("$.data.features[1].properties.hazardIndexNormalized").hasJsonPath())
            .andExpect(jsonPath("$.data.features[1].properties.hazardIndexNormalized").value(nullValue()));
        mvc.perform(get(url).param("bbox", "-176,-6,-174,-4"))
            .andExpect(jsonPath("$.data.features[*].id", contains("s4")));
        mvc.perform(get(url).param("bbox", "-180,40,180,60"))
            .andExpect(jsonPath("$.data.features", hasSize(0)));
        mvc.perform(get(url).param("bbox", "110,30,130,10"))
            .andExpect(jsonPath("$.code").value(400));
        mvc.perform(get(url).param("bbox", ""))
            .andExpect(jsonPath("$.code").value(400));
    }
}

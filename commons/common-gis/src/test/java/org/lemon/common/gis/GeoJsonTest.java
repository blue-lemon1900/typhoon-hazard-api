package org.lemon.common.gis;

import org.geotools.data.geojson.GeoJSONReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.locationtech.jts.geom.Point;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeoJsonTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    record Attributes(String name, List<Integer> levels) {}

    @Test
    void writesGeoToolsFeaturesInOrderAndPreservesSourcePrecision() {
        var collection = GeoJsonFeatureCollection.points(
            List.of(new Attributes("180", List.of(7)), new Attributes("180.000001", List.of(7, 10)),
                new Attributes("360", List.of()), new Attributes("-180", List.of())),
            Attributes::name, row -> new BigDecimal(row.name()), row -> BigDecimal.TEN);
        var result = JSON.readTree(JSON.writeValueAsBytes(collection));
        assertEquals("FeatureCollection", result.get("type").asString());
        var features = result.get("features");
        assertEquals(List.of(180.0, -179.999999, 0.0, -180.0), features.valueStream()
            .map(feature -> feature.at("/geometry/coordinates/0").asDouble()).toList());
        assertEquals("180.000001", features.at("/1/id").asString());
        assertEquals(10, features.at("/1/geometry/coordinates/1").asDouble());
        assertEquals(10, features.at("/1/properties/levels/1").asInt());
    }

    @Test
    void geoToolsCanReadGeneratedPoints() {
        var collection = GeoJsonFeatureCollection.points(List.of(new Attributes("测站", List.of(7, 10))),
            row -> "1920000000000000101", row -> new BigDecimal("121.123456"), row -> new BigDecimal("-5.75"));
        var json = JSON.writeValueAsString(collection);
        assertEquals("1920000000000000101", JSON.readTree(json).at("/features/0/id").asString());
        var parsed = GeoJSONReader.parseFeatureCollection(json);
        try (var features = parsed.features()) {
            var feature = features.next();
            assertEquals("测站", feature.getAttribute("name"));
            var point = assertInstanceOf(Point.class, feature.getDefaultGeometry());
            assertEquals(121.123456, point.getX());
            assertEquals(-5.75, point.getY());
            assertFalse(features.hasNext());
        }
    }

    @Test
    void writesEmptyFeatureCollection() {
        var collection = GeoJsonFeatureCollection.points(List.<Attributes>of(), Attributes::name,
            row -> BigDecimal.ZERO, row -> BigDecimal.ZERO);
        assertEquals(JSON.readTree("""
            {"type":"FeatureCollection","features":[]}
            """), JSON.readTree(JSON.writeValueAsBytes(collection)));
    }

    @Test
    void rejectsInvalidPoints() {
        assertThrows(IllegalArgumentException.class, () -> GeoJsonFeatureCollection.points(
            List.of("a"), id -> id, id -> BigDecimal.ZERO, id -> BigDecimal.valueOf(91)));
        assertThrows(IllegalArgumentException.class, () -> GeoJsonFeatureCollection.points(
            List.of("b"), id -> id, id -> BigDecimal.valueOf(361), id -> BigDecimal.ZERO));
    }

    @Test
    void parsesOrdinaryAndWrappedBounds() {
        assertFalse(BoundingBox.parse("-180, -90, 180, 90").isCrossingAntimeridian());
        assertTrue(BoundingBox.parse("170.1,0,-172,45").isCrossingAntimeridian());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1,2,3", "1,2,3,", "1,2,3,4,5", "0,0,181,1", "0,-91,1,1", "0,4,1,2", "NaN,1,2,3"})
    void rejectsInvalidBounds(String bbox) {
        assertThrows(IllegalArgumentException.class, () -> BoundingBox.parse(bbox));
    }
}

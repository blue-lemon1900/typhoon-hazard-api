package org.lemon.common.gis.geojson;

import org.geotools.data.collection.ListFeatureCollection;
import org.geotools.data.geojson.GeoJSONWriter;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.Point;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** 将当前响应的业务属性交给 Jackson 处理，使用 GeoTools 编码完整的要素集合。 */
public final class GeoJsonFeatureCollectionSerializer extends ValueSerializer<GeoJsonFeatureCollection<?>> {

    @Override
    public void serialize(GeoJsonFeatureCollection<?> value, JsonGenerator generator, SerializationContext context) {
        var type = new SimpleFeatureTypeBuilder();
        type.setName("points");
        type.add("geometry", Point.class, DefaultGeographicCRS.WGS84);

        // JsonNode 保留嵌套风圈、数值和 null，避免 GeoTools 将不识别的属性转成字符串。
        List<JsonNode> properties = value.entries.stream()
            .map(entry -> context.<JsonNode>valueToTree(entry.properties())).toList();
        var fields = properties.stream().flatMap(node -> node.propertyNames().stream()).distinct().toList();
        fields.forEach(name -> type.add(name, JsonNode.class));
        var schema = type.buildFeatureType();
        var features = new ListFeatureCollection(schema);
        var builder = new SimpleFeatureBuilder(schema);
        for (int i = 0; i < value.entries.size(); i++) {
            var entry = value.entries.get(i);
            var attributes = properties.get(i);
            builder.add(entry.point());
            for (String name : fields) {
                builder.add(attributes.get(name));
            }
            features.add(builder.buildFeature(entry.id()));
        }

        var output = new ByteArrayOutputStream();
        try (var writer = new GeoJSONWriter(output)) {
            writer.setMaxDecimals(6);
            // 空集合也由 GeoTools 写出完整的 FeatureCollection。
            writer.writeFeatureCollection(features);
        } catch (IOException e) {
            throw new UncheckedIOException("GeoTools 写入 GeoJSON 失败", e);
        }
        generator.writeRawValue(output.toString(StandardCharsets.UTF_8));
    }
}

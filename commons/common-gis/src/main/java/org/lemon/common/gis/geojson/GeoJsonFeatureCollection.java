package org.lemon.common.gis.geojson;

import org.locationtech.jts.geom.CoordinateXY;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import tools.jackson.databind.annotation.JsonSerialize;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/** 有序点集。业务模块只指定主键、经纬度列，GeoTools 负责写出 GeoJSON。 */
@JsonSerialize(using = GeoJsonFeatureCollectionSerializer.class)
public final class GeoJsonFeatureCollection<T> {

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory(new PrecisionModel(), 4326);
    private static final BigDecimal HALF_TURN = BigDecimal.valueOf(180);
    private static final BigDecimal FULL_TURN = BigDecimal.valueOf(360);

    record Entry<T>(String id, Point point, T properties) {}

    final List<Entry<T>> entries;

    private GeoJsonFeatureCollection(List<Entry<T>> entries) {
        this.entries = entries;
    }

    /** 输入同一种 VO，属性遵循应用的 Jackson 配置，包括字段忽略、时间和大整数规则。 */
    public static <T> GeoJsonFeatureCollection<T> points(
        List<T> rows, Function<T, String> id,
        Function<T, BigDecimal> longitude, Function<T, BigDecimal> latitude) {
        return new GeoJsonFeatureCollection<>(rows.stream()
            .map(row -> new Entry<>(Objects.requireNonNull(id.apply(row), "缺少要素 ID"),
                point(longitude.apply(row), latitude.apply(row)), row))
            .toList());
    }

    private static Point point(BigDecimal longitude, BigDecimal latitude) {
        if (longitude == null || latitude == null
            || longitude.compareTo(HALF_TURN.negate()) < 0 || longitude.compareTo(FULL_TURN) > 0
            || latitude.abs().compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("来源经度须在 [-180,360]，纬度须在 [-90,90]");
        }
        // 来源经度包含 0～360°，先用十进制做减法，避免跨日期变更线时损失精度。
        var lon = longitude.compareTo(HALF_TURN) > 0 ? longitude.subtract(FULL_TURN) : longitude;
        return GEOMETRY_FACTORY.createPoint(new CoordinateXY(lon.doubleValue(), latitude.doubleValue()));
    }
}

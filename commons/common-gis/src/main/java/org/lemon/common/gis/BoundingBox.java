package org.lemon.common.gis;

import java.math.BigDecimal;

/** WGS84 可视范围，西界大于东界表示跨越国际日期变更线。 */
public record BoundingBox(BigDecimal west, BigDecimal south, BigDecimal east, BigDecimal north) {

    public BoundingBox {
        if (west.abs().compareTo(BigDecimal.valueOf(180)) > 0 || east.abs().compareTo(BigDecimal.valueOf(180)) > 0
            || south.abs().compareTo(BigDecimal.valueOf(90)) > 0 || north.abs().compareTo(BigDecimal.valueOf(90)) > 0
            || south.compareTo(north) > 0) {
            throw new IllegalArgumentException("bbox 经度须在 [-180,180]，纬度须在 [-90,90] 且南界不能高于北界");
        }
    }

    /** 解析 west,south,east,north 格式的地图视窗。 */
    public static BoundingBox parse(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("bbox 须按西、南、东、北传入四个逗号分隔的坐标");
        }
        return new BoundingBox(coordinate(parts[0]), coordinate(parts[1]), coordinate(parts[2]), coordinate(parts[3]));
    }

    private static BigDecimal coordinate(String value) {
        String trimmed = value.trim();
        if (!trimmed.matches("[+-]?[0-9]+([.][0-9]+)?")) {
            throw new IllegalArgumentException("bbox 坐标必须为十进制数");
        }
        return new BigDecimal(trimmed);
    }

    public boolean isCrossingAntimeridian() {
        return west.compareTo(east) > 0;
    }
}

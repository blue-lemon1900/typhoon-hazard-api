package org.lemon.common.gis.raster;

/** 栅格数值对应的颜色分级。上限采用开区间。 */
public record HazardRasterClass(
    int level,
    double minInclusive,
    double maxExclusive,
    String color) {
}

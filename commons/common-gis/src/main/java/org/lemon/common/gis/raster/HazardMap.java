package org.lemon.common.gis.raster;

/** WGS84 经纬度范围内的透明危险性图。 */
public record HazardMap(byte[] png, double west, double south, double east, double north) {
}

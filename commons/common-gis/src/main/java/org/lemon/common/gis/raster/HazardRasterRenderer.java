package org.lemon.common.gis.raster;

import org.geotools.coverage.grid.GridCoverage2D;
import org.geotools.gce.geotiff.GeoTiffReader;
import org.geotools.coverage.processing.Operations;
import org.geotools.referencing.crs.DefaultGeographicCRS;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/** 将 Python 输出的单波段 GeoTIFF 栅格按危险等级渲染为透明 PNG。 */
public final class HazardRasterRenderer {

    private HazardRasterRenderer() {
    }

    /**
     * 读取单波段 GeoTIFF，并将每个像元按颜色分级写成透明 PNG。
     * GeoTIFF 的地理范围和坐标系由调用方随地图结果一并保存，PNG 本身只承载像素。
     *
     * @param geoTiff GeoTIFF 二进制内容
     * @param classes 颜色分级
     * @param noData NoData 值，传入 null 时只按分级匹配
     * @return PNG 二进制内容
     */
    public static byte[] renderPng(byte[] geoTiff, List<HazardRasterClass> classes, Double noData)
        throws IOException {
        if (geoTiff == null || geoTiff.length == 0) {
            throw new IllegalArgumentException("GeoTIFF 内容不能为空");
        }
        if (classes == null || classes.isEmpty()) {
            throw new IllegalArgumentException("危险图颜色分级不能为空");
        }

        GeoTiffReader reader = new GeoTiffReader(new ByteArrayInputStream(geoTiff));
        GridCoverage2D coverage = null;
        try {
            coverage = reader.read();
            if (coverage == null || coverage.getNumSampleDimensions() == 0) {
                throw new IOException("GeoTIFF 没有可读取的栅格波段");
            }
            RenderedImage image = coverage.getRenderedImage();
            Raster source = image.getData();
            BufferedImage output = new BufferedImage(
                image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    double value = source.getSampleDouble(x + source.getMinX(), y + source.getMinY(), 0);
                    output.setRGB(x, y, colorFor(value, classes, noData));
                }
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            if (!ImageIO.write(output, "png", outputStream)) {
                throw new IOException("当前运行环境没有 PNG 编码器");
            }
            return outputStream.toByteArray();
        } finally {
            if (coverage != null) {
                coverage.dispose(true);
            }
            reader.dispose();
        }
    }

    /** 将栅格重投影到经度、纬度顺序的 WGS84 后渲染。 */
    public static HazardMap renderWgs84(byte[] geoTiff, List<HazardRasterClass> classes, Double noData)
        throws IOException {
        if (geoTiff == null || geoTiff.length == 0 || classes == null || classes.isEmpty()) {
            throw new IllegalArgumentException("GeoTIFF 和颜色分级不能为空");
        }
        GeoTiffReader reader = new GeoTiffReader(new ByteArrayInputStream(geoTiff));
        GridCoverage2D source = null;
        GridCoverage2D projected = null;
        try {
            source = reader.read();
            if (source == null || source.getCoordinateReferenceSystem() == null
                || source.getNumSampleDimensions() == 0) {
                throw new IOException("GeoTIFF 缺少栅格波段或坐标系");
            }
            projected = (GridCoverage2D) Operations.DEFAULT.resample(source, DefaultGeographicCRS.WGS84);
            var envelope = projected.getEnvelope2D();
            RenderedImage image = projected.getRenderedImage();
            Raster raster = image.getData();
            BufferedImage output = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    output.setRGB(x, y, colorFor(raster.getSampleDouble(
                        x + raster.getMinX(), y + raster.getMinY(), 0), classes, noData));
                }
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            if (!ImageIO.write(output, "png", bytes)) {
                throw new IOException("当前运行环境没有 PNG 编码器");
            }
            return new HazardMap(bytes.toByteArray(), envelope.getMinX(), envelope.getMinY(),
                envelope.getMaxX(), envelope.getMaxY());
        } catch (RuntimeException ex) {
            throw new IOException("GeoTIFF 重投影或渲染失败", ex);
        } finally {
            if (projected != null && projected != source) {
                projected.dispose(true);
            }
            if (source != null) {
                source.dispose(true);
            }
            reader.dispose();
        }
    }

    private static int colorFor(double value, List<HazardRasterClass> classes, Double noData) {
        if (!Double.isFinite(value) || (noData != null && Double.compare(value, noData) == 0)) {
            return 0;
        }
        for (HazardRasterClass rasterClass : classes) {
            if (value >= rasterClass.minInclusive() && value < rasterClass.maxExclusive()) {
                return parseColor(rasterClass.color()).getRGB();
            }
        }
        return 0;
    }

    private static Color parseColor(String color) {
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("颜色不能为空");
        }
        String hex = color.startsWith("#") ? color.substring(1) : color;
        if (hex.length() == 6) {
            return new Color(Integer.parseInt(hex, 16));
        }
        if (hex.length() == 8) {
            long value = Long.parseLong(hex, 16);
            return new Color((int) ((value >> 16) & 0xFF), (int) ((value >> 8) & 0xFF),
                (int) (value & 0xFF), (int) ((value >> 24) & 0xFF));
        }
        throw new IllegalArgumentException("颜色必须使用 #RRGGBB 或 #AARRGGBB 格式");
    }
}

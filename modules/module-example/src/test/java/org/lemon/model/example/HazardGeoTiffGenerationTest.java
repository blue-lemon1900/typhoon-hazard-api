package org.lemon.model.example;

import org.junit.jupiter.api.Test;
import org.lemon.common.gis.raster.HazardRasterClass;
import org.lemon.common.gis.raster.HazardRasterRenderer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** 手动调用 Python GeoTIFF 接口并生成危险性 PNG 的测试方法。 */
class HazardGeoTiffGenerationTest {

    private static final List<HazardRasterClass> DEFAULT_CLASSES = List.of(
        new HazardRasterClass(0, 0.0, 0.2, "#2ca25f"),
        new HazardRasterClass(1, 0.2, 0.4, "#7fcdbb"),
        new HazardRasterClass(2, 0.4, 0.6, "#fdae61"),
        new HazardRasterClass(3, 0.6, 0.8, "#f46d43"),
        new HazardRasterClass(4, 0.8, Double.POSITIVE_INFINITY, "#d73027"));

    @Test
    void downloadsGeoTiffAndRendersHazardPng() throws Exception {
        String typhoonId = firstNonBlank(
            System.getProperty("hazard.typhoon-id"),
            System.getenv("HAZARD_TYPHOON_ID"));
        assumeTrue(typhoonId != null, "设置 -Dhazard.typhoon-id 或 HAZARD_TYPHOON_ID 后运行手动测试");

        String baseUrl = firstNonBlank(
            System.getProperty("hazard.python-base-url"),
            System.getenv("HAZARD_PYTHON_BASE_URL"),
            "http://127.0.0.1:8000");
        int resolutionMeters = Integer.parseInt(firstNonBlank(
            System.getProperty("hazard.resolution-m"),
            System.getenv("HAZARD_RESOLUTION_M"),
            "1000"));
        Path outputDirectory = Path.of(firstNonBlank(
            System.getProperty("hazard.output-dir"),
            System.getenv("HAZARD_OUTPUT_DIR"),
            "build/hazard-map-output"));
        Files.createDirectories(outputDirectory);

        byte[] geoTiff = requestGeoTiff(baseUrl, typhoonId, resolutionMeters);
        String fileStem = "hazard_index_normalized_" + typhoonId + "_" + resolutionMeters + "m";
        Path tiffPath = outputDirectory.resolve(fileStem + ".tif");
        Path pngPath = outputDirectory.resolve(fileStem + ".png");
        Files.write(tiffPath, geoTiff);

        byte[] png = HazardRasterRenderer.renderPng(geoTiff, DEFAULT_CLASSES, -9999.0);
        Files.write(pngPath, png);

        System.out.println("GeoTIFF 已保存到 " + tiffPath.toAbsolutePath());
        System.out.println("危险性 PNG 已保存到 " + pngPath.toAbsolutePath());
    }

    private byte[] requestGeoTiff(String baseUrl, String typhoonId, int resolutionMeters)
        throws IOException, InterruptedException {
        if (resolutionMeters <= 0) {
            throw new IllegalArgumentException("hazard.resolution-m 必须为正整数");
        }
        String url = trimTrailingSlash(baseUrl) + "/api/typhoons/" + typhoonId
            + "/hazard-geotiff?resolution_m=" + resolutionMeters;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofMinutes(5))
            .header("Accept", "image/tiff")
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
        HttpResponse<byte[]> response = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build()
            .send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            String body = new String(response.body(), StandardCharsets.UTF_8);
            fail("Python GeoTIFF 请求失败，HTTP " + response.statusCode() + "，响应：" + body);
        }
        if (response.body().length == 0) {
            fail("Python GeoTIFF 响应为空");
        }
        return response.body();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}

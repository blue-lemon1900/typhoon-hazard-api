package org.lemon.model.example.hazard;

import org.lemon.common.gis.raster.HazardRasterClass;
import org.lemon.common.gis.raster.HazardRasterRenderer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** 手动批量生成危险图，普通服务启动和测试不会执行。 */
public final class HazardMapGenerator {
    private static final List<HazardRasterClass> CLASSES = List.of(
        new HazardRasterClass(0, 0, 0.2, "#2ca25f"),
        new HazardRasterClass(1, 0.2, 0.4, "#7fcdbb"),
        new HazardRasterClass(2, 0.4, 0.6, "#fdae61"),
        new HazardRasterClass(3, 0.6, 0.8, "#f46d43"),
        new HazardRasterClass(4, 0.8, Double.POSITIVE_INFINITY, "#d73027"));

    private HazardMapGenerator() {}

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            throw new IllegalArgumentException("请传入一个或多个台风 ID");
        }
        int resolution = Integer.parseInt(env("HAZARD_RESOLUTION_M", "1000"));
        String base = env("HAZARD_PYTHON_BASE_URL", "http://127.0.0.1:8000");
        Path directory = Path.of(env("HAZARD_OUTPUT_DIR", HazardMapStore.DEFAULT_DIRECTORY));
        int failures = generate(args, base, resolution, directory);
        if (failures > 0) throw new IllegalStateException(failures + " 个台风生成失败");
    }

    public static int generate(String[] args, String baseUrl, int resolution, Path directory) throws Exception {
        if (args.length == 0) throw new IllegalArgumentException("请传入一个或多个台风 ID");
        for (String id : args) HazardMapStore.validate(id, resolution);
        String base = baseUrl.replaceAll("/+$", "");
        var store = new HazardMapStore(directory);
        var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10)).build();
        int failures = 0;
        for (String id : args) {
            try {
                var request = HttpRequest.newBuilder(URI.create(base + "/api/typhoons/" + id
                        + "/hazard-geotiff?resolution_m=" + resolution))
                    .timeout(Duration.ofMinutes(5)).header("Accept", "image/tiff")
                    .POST(HttpRequest.BodyPublishers.noBody()).build();
                var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() != 200 || response.body().length == 0) {
                    throw new IllegalStateException("HTTP " + response.statusCode() + " "
                        + new String(response.body(), StandardCharsets.UTF_8));
                }
                store.save(id, resolution, HazardRasterRenderer.renderWgs84(response.body(), CLASSES, -9999.0));
                System.out.println("生成成功 " + id + "，目录 " + directory.toAbsolutePath());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw ex;
            } catch (Exception ex) {
                failures++;
                System.err.println("生成失败 " + id + "，" + ex.getMessage());
            }
        }
        return failures;
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}

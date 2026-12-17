package org.lemon.model.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.lemon.common.gis.raster.HazardMap;
import org.lemon.common.gis.raster.HazardRasterClass;
import org.lemon.common.gis.raster.HazardRasterRenderer;
import org.lemon.model.example.controller.HazardMapController;
import org.lemon.model.example.hazard.HazardMapStore;
import org.lemon.model.example.hazard.HazardMapGenerator;
import org.lemon.common.web.handler.GlobalExceptionHandler;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HazardMapTest {
    @TempDir Path directory;

    @Test
    void reprojectsProjectedTiffAndServesImageAndBounds() throws Exception {
        byte[] tiff;
        try (var input = getClass().getResourceAsStream("/hazard-projected.tif")) {
            tiff = input.readAllBytes();
        }
        HazardMap map = HazardRasterRenderer.renderWgs84(tiff,
            List.of(new HazardRasterClass(0, 0, 1, "#fdae61")), -9999.0);
        assertTrue(map.west() > 110 && map.east() < 117);
        assertTrue(map.south() > 20 && map.north() < 26);
        var image = ImageIO.read(new ByteArrayInputStream(map.png()));
        assertNotNull(image);
        assertEquals(0xfffdae61, image.getRGB(image.getWidth()/2, image.getHeight()/2));
        assertEquals(0, image.getRGB(0, 0) >>> 24);

        var store = new HazardMapStore(directory);
        store.save("storm-1", 1000, map);
        assertArrayEquals(map.png(), store.load("storm-1", 1000).png());
        var mvc = MockMvcBuilders.standaloneSetup(new HazardMapController(directory.toString()))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setMessageConverters(new ByteArrayHttpMessageConverter(), new JacksonJsonHttpMessageConverter(JsonMapper.builder().build())).build();
        mvc.perform(get("/typhoon/storm-1/hazard-map"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.crs").value("EPSG:4326"))
            .andExpect(jsonPath("$.data.bounds[0]").value(map.west()))
            .andExpect(jsonPath("$.data.imageUrl").value("hazard-map/image?resolutionM=1000"));
        mvc.perform(get("/typhoon/storm-1/hazard-map/image"))
            .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG))
            .andExpect(content().bytes(map.png()));
        mvc.perform(get("/typhoon/storm-1/hazard-map?resolutionM=500")).andExpect(status().isNotFound());
        mvc.perform(get("/typhoon/bad.id/hazard-map")).andExpect(status().isBadRequest());
        mvc.perform(get("/typhoon/storm-1/hazard-map?resolutionM=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/typhoon/storm-1/hazard-map?resolutionM=abc")).andExpect(status().isBadRequest());
        assertThrows(IllegalArgumentException.class, () -> store.load("../escape", 1000));
        assertFalse(Files.exists(directory.resolve("hazard_escape_1000m.zip")));
    }

    @Test
    void generatesEachIdAndContinuesAfterFailure() throws Exception {
        byte[] tiff;
        try (var input = getClass().getResourceAsStream("/hazard-projected.tif")) {
            tiff = input.readAllBytes();
        }
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var requests = new java.util.ArrayList<String>();
        server.createContext("/api/typhoons/", exchange -> {
            requests.add(exchange.getRequestURI().toString());
            boolean fail = exchange.getRequestURI().getPath().contains("/bad/");
            byte[] body = fail ? "failed".getBytes() : tiff;
            exchange.sendResponseHeaders(fail ? 500 : 200, body.length);
            try (var output = exchange.getResponseBody()) { output.write(body); }
        });
        server.start();
        try {
            int failed = HazardMapGenerator.generate(new String[]{"first", "bad", "last"},
                "http://127.0.0.1:" + server.getAddress().getPort(), 1000, directory);
            assertEquals(1, failed);
            assertEquals(3, requests.size());
            assertTrue(requests.get(0).endsWith("/first/hazard-geotiff?resolution_m=1000"));
            assertNotNull(new HazardMapStore(directory).load("first", 1000));
            assertNotNull(new HazardMapStore(directory).load("last", 1000));
            assertNull(new HazardMapStore(directory).load("bad", 1000));
            assertThrows(IllegalArgumentException.class, () -> HazardMapGenerator.generate(
                new String[]{"first", "../bad"}, "http://localhost", 1000, directory));
        } finally {
            server.stop(0);
        }
    }
}

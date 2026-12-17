package org.lemon.model.example.hazard;

import org.lemon.common.gis.raster.HazardMap;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/** 将图片和范围保存在同一个文件，避免读取到不同版本的数据。 */
public final class HazardMapStore {
    public static final String DEFAULT_DIRECTORY = "hazard-map-output";
    private final Path directory;

    public HazardMapStore(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    public static void validate(String id, int resolution) {
        if (id == null || !id.matches("[A-Za-z0-9_-]{1,36}") || resolution <= 0) {
            throw new IllegalArgumentException("台风 ID 须为 1 至 36 位字母、数字、下划线或连字符，分辨率须为正整数");
        }
    }

    private Path path(String id, int resolution) {
        validate(id, resolution);
        return directory.resolve("hazard_" + id + "_" + resolution + "m.zip");
    }

    public void save(String id, int resolution, HazardMap map) throws IOException {
        Path target = path(id, resolution);
        Files.createDirectories(directory);
        Path temp = Files.createTempFile(directory, ".hazard-", ".tmp");
        try {
            Properties properties = new Properties();
            properties.setProperty("west", Double.toString(map.west()));
            properties.setProperty("south", Double.toString(map.south()));
            properties.setProperty("east", Double.toString(map.east()));
            properties.setProperty("north", Double.toString(map.north()));
            try (var zip = new ZipOutputStream(Files.newOutputStream(temp))) {
                zip.putNextEntry(new ZipEntry("bounds.properties"));
                properties.store(zip, null);
                zip.closeEntry();
                zip.putNextEntry(new ZipEntry("map.png"));
                zip.write(map.png());
                zip.closeEntry();
            }
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                throw new IOException("存储目录不支持原子替换", ex);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public HazardMap load(String id, int resolution) throws IOException {
        Path file = path(id, resolution);
        if (!Files.exists(file)) return null;
        Properties bounds = new Properties();
        byte[] png = null;
        try (var zip = new ZipInputStream(Files.newInputStream(file))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.getName().equals("bounds.properties")) {
                    bounds.load(new ByteArrayInputStream(zip.readAllBytes()));
                } else if (entry.getName().equals("map.png")) {
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    zip.transferTo(output);
                    png = output.toByteArray();
                }
            }
            if (png == null || png.length == 0) throw new IOException("危险图缺少 PNG");
            return new HazardMap(png, Double.parseDouble(bounds.getProperty("west")),
                Double.parseDouble(bounds.getProperty("south")), Double.parseDouble(bounds.getProperty("east")),
                Double.parseDouble(bounds.getProperty("north")));
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new IOException("危险图范围无效", ex);
        }
    }
}

package org.lemon.model.example.controller;

import org.lemon.common.core.domain.R;
import org.lemon.common.gis.raster.HazardMap;
import org.lemon.model.example.hazard.HazardMapStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/typhoon")
public class HazardMapController {
    private final HazardMapStore store;

    public HazardMapController(@Value("${hazard.output-dir:${HAZARD_OUTPUT_DIR:hazard-map-output}}") String directory) {
        this.store = new HazardMapStore(Path.of(directory));
    }

    public record MapInfo(String typhoonId, int resolutionM, String crs, List<Double> bounds, String imageUrl) {
    }

    @GetMapping("/{typhoonId}/hazard-map")
    public R<MapInfo> metadata(@PathVariable String typhoonId, @RequestParam(defaultValue = "1000") int resolutionM) {
        HazardMap map = load(typhoonId, resolutionM);
        return R.ok(new MapInfo(typhoonId, resolutionM, "EPSG:4326", List.of(map.west(), map.south(), map.east(), map.north()), "hazard-map/image?resolutionM=" + resolutionM));
    }

    @GetMapping(value = "/{typhoonId}/hazard-map/image", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> image(@PathVariable String typhoonId, @RequestParam(defaultValue = "1000") int resolutionM) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.IMAGE_PNG).body(load(typhoonId, resolutionM).png());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Void> handleStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).build();
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Void> handleInvalidParameter(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().build();
    }

    private HazardMap load(String id, int resolution) {
        try {
            HazardMap map = store.load(id, resolution);
            if (map == null) throw new ResponseStatusException(NOT_FOUND, "尚未生成对应危险图");
            return map;
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST, ex.getMessage(), ex);
        } catch (IOException ex) {
            throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "读取危险图失败", ex);
        }
    }
}

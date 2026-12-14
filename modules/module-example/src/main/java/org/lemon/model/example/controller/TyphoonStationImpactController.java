package org.lemon.model.example.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.lemon.common.core.constant.HttpStatus;
import org.lemon.common.core.domain.R;
import org.lemon.common.gis.BoundingBox;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.common.web.core.BaseController;
import org.lemon.model.example.domain.vo.TyphoonStationMapVo;
import org.lemon.model.example.service.TyphoonStationImpactService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 台风站点影响查询。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/typhoon")
public class TyphoonStationImpactController extends BaseController {

    private final TyphoonStationImpactService typhoonStationImpactService;

    /** 查询可视范围内的站点地图要素，bbox 按西、南、东、北排列。 */
    @GetMapping("/{typhoonId}/station-impacts/geojson")
    public R<GeoJsonFeatureCollection<TyphoonStationMapVo>> stationImpactMap(
        @PathVariable @NotBlank @Size(max = 36) String typhoonId,
        @RequestParam(required = false) String bbox) {
        BoundingBox bounds;
        try {
            bounds = bbox == null ? null : BoundingBox.parse(bbox);
        } catch (IllegalArgumentException ex) {
            return R.fail(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        return R.ok(typhoonStationImpactService.selectStationImpactMap(typhoonId, bounds));
    }
}

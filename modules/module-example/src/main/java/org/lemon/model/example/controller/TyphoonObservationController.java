package org.lemon.model.example.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.lemon.common.core.domain.R;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.common.web.core.BaseController;
import org.lemon.model.example.domain.vo.TyphoonObservationVo;
import org.lemon.model.example.service.TyphoonObservationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 台风实测轨迹查询。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/typhoon")
public class TyphoonObservationController extends BaseController {

    private final TyphoonObservationService typhoonObservationService;

    /** 查询指定台风的全部实测轨迹点。 */
    @GetMapping("/{typhoonId}/observations")
    public R<GeoJsonFeatureCollection<TyphoonObservationVo>> observations(
        @PathVariable @NotBlank @Size(max = 36) String typhoonId) {
        return R.ok(typhoonObservationService.selectObservationsByTyphoonId(typhoonId));
    }
}

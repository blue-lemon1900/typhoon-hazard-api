package org.lemon.model.example.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.lemon.common.core.domain.R;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.common.web.core.BaseController;
import org.lemon.model.example.domain.vo.TyphoonForecastVo;
import org.lemon.model.example.service.TyphoonForecastService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 台风预报轨迹查询。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/typhoon")
public class TyphoonForecastController extends BaseController {

    private final TyphoonForecastService typhoonForecastService;

    /** 查询指定实测点对应的各机构预报轨迹。 */
    @GetMapping("/observations/{observationId}/forecasts")
    public R<GeoJsonFeatureCollection<TyphoonForecastVo>> forecasts(
        @PathVariable @NotBlank @Size(max = 36) String observationId) {
        return R.ok(typhoonForecastService.selectForecastsByObservationId(observationId));
    }
}

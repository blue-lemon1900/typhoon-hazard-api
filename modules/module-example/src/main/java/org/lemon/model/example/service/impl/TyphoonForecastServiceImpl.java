package org.lemon.model.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.model.example.domain.vo.TyphoonForecastVo;
import org.lemon.model.example.mapper.TyphoonForecastMapper;
import org.lemon.model.example.service.TyphoonForecastService;
import org.springframework.stereotype.Service;

/**
 * 台风预报轨迹查询服务实现。
 */
@RequiredArgsConstructor
@Service
public class TyphoonForecastServiceImpl implements TyphoonForecastService {

    private final TyphoonForecastMapper forecastMapper;

    @Override
    public GeoJsonFeatureCollection<TyphoonForecastVo> selectForecastsByObservationId(String observationId) {
        var points = forecastMapper.selectForecastsByObservationId(observationId);
        return GeoJsonFeatureCollection.points(points, TyphoonForecastVo::getId,
            TyphoonForecastVo::getLongitude, TyphoonForecastVo::getLatitude);
    }
}

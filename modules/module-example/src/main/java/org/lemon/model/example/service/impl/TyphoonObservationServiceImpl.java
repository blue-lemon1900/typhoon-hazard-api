package org.lemon.model.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.model.example.domain.vo.TyphoonObservationVo;
import org.lemon.model.example.mapper.TyphoonObservationMapper;
import org.lemon.model.example.service.TyphoonObservationService;
import org.springframework.stereotype.Service;

/**
 * 台风实测轨迹查询服务实现。
 */
@RequiredArgsConstructor
@Service
public class TyphoonObservationServiceImpl implements TyphoonObservationService {

    private final TyphoonObservationMapper observationMapper;

    @Override
    public GeoJsonFeatureCollection<TyphoonObservationVo> selectObservationsByTyphoonId(String typhoonId) {
        var points = observationMapper.selectObservationsByTyphoonId(typhoonId);
        return GeoJsonFeatureCollection.points(points, TyphoonObservationVo::getId,
            TyphoonObservationVo::getLongitude, TyphoonObservationVo::getLatitude);
    }
}

package org.lemon.model.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.lemon.common.gis.BoundingBox;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.model.example.domain.vo.TyphoonStationMapVo;
import org.lemon.model.example.mapper.TyphoonStationImpactMapper;
import org.lemon.model.example.service.TyphoonStationImpactService;
import org.springframework.stereotype.Service;

/**
 * 台风站点影响查询服务实现。
 */
@RequiredArgsConstructor
@Service
public class TyphoonStationImpactServiceImpl implements TyphoonStationImpactService {

    private final TyphoonStationImpactMapper stationImpactMapper;

    @Override
    public GeoJsonFeatureCollection<TyphoonStationMapVo> selectStationImpactMap(String typhoonId, BoundingBox bbox) {
        var stations = stationImpactMapper.selectStationImpactMap(typhoonId, bbox);
        return GeoJsonFeatureCollection.points(stations, TyphoonStationMapVo::getStationId,
            TyphoonStationMapVo::getLongitude, TyphoonStationMapVo::getLatitude);
    }
}

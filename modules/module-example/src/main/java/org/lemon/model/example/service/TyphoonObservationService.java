package org.lemon.model.example.service;

import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.model.example.domain.vo.TyphoonObservationVo;

/**
 * 台风实测轨迹查询服务。
 */
public interface TyphoonObservationService {

    /** 按观测时间升序查询实测轨迹及各级风圈。 */
    GeoJsonFeatureCollection<TyphoonObservationVo> selectObservationsByTyphoonId(String typhoonId);
}

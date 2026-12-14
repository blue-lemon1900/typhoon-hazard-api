package org.lemon.model.example.service;

import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.model.example.domain.vo.TyphoonForecastVo;

/**
 * 台风预报轨迹查询服务。
 */
public interface TyphoonForecastService {

    /** 按机构、起报时间和预报时效查询实测点对应的预报轨迹。 */
    GeoJsonFeatureCollection<TyphoonForecastVo> selectForecastsByObservationId(String observationId);
}

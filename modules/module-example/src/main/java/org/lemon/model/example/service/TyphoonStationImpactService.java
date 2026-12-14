package org.lemon.model.example.service;

import org.lemon.common.gis.BoundingBox;
import org.lemon.common.gis.geojson.GeoJsonFeatureCollection;
import org.lemon.model.example.domain.vo.TyphoonStationMapVo;

/**
 * 台风站点影响查询服务。
 */
public interface TyphoonStationImpactService {

    /** 查询可定位的站点，未传范围时包含该台风的所有可定位站点。 */
    GeoJsonFeatureCollection<TyphoonStationMapVo> selectStationImpactMap(String typhoonId, BoundingBox bbox);
}

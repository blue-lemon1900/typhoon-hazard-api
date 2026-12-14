package org.lemon.model.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.lemon.common.gis.BoundingBox;
import org.lemon.common.mybatis.core.mapper.BaseMapperPlus;
import org.lemon.model.example.domain.TyphoonStationImpact;
import org.lemon.model.example.domain.vo.TyphoonStationMapVo;

import java.util.List;

/**
 * 台风站点影响统计，每场台风对每个站点保留一条最新计算结果数据层。
 */
public interface TyphoonStationImpactMapper extends BaseMapperPlus<TyphoonStationImpact, TyphoonStationImpact> {

    /** 按地图视窗查询站点位置及危险性指标。 */
    List<TyphoonStationMapVo> selectStationImpactMap(@Param("typhoonId") String typhoonId,
                                                    @Param("bbox") BoundingBox bbox);
}

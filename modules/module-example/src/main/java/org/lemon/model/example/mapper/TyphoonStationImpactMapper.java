package org.lemon.model.example.mapper;

import org.lemon.common.mybatis.core.mapper.BaseMapperPlus;
import org.lemon.model.example.domain.TyphoonStationImpact;

/**
 * 台风站点影响统计，每场台风对每个站点保留一条最新计算结果数据层。
 */
public interface TyphoonStationImpactMapper extends BaseMapperPlus<TyphoonStationImpact, TyphoonStationImpact> {
}

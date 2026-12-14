package org.lemon.model.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.lemon.common.mybatis.core.mapper.BaseMapperPlus;
import org.lemon.model.example.domain.TyphoonForecast;
import org.lemon.model.example.domain.vo.TyphoonForecastVo;

import java.util.List;

/**
 * 各机构在不同起报时次发布的台风预报轨迹点数据层。
 */
public interface TyphoonForecastMapper extends BaseMapperPlus<TyphoonForecast, TyphoonForecast> {

    /** 查询指定实测点的各机构预报轨迹点。 */
    List<TyphoonForecastVo> selectForecastsByObservationId(@Param("observationId") String observationId);
}

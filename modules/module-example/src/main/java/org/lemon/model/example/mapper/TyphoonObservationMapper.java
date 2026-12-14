package org.lemon.model.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.lemon.common.mybatis.core.mapper.BaseMapperPlus;
import org.lemon.model.example.domain.TyphoonObservation;
import org.lemon.model.example.domain.vo.TyphoonObservationVo;

import java.util.List;

/**
 * 台风实测轨迹点数据层。
 */
public interface TyphoonObservationMapper extends BaseMapperPlus<TyphoonObservation, TyphoonObservation> {

    /** 查询实测点及风圈，保留没有风圈资料的实测点。 */
    List<TyphoonObservationVo> selectObservationsByTyphoonId(@Param("typhoonId") String typhoonId);
}

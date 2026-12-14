package org.lemon.model.example.mapper;

import org.lemon.common.mybatis.core.mapper.BaseMapperPlus;
import org.lemon.model.example.domain.TyphoonWindRadius;

/**
 * 台风实测轨迹点风圈，每条记录对应一个风速阈值的四象限半径数据层。
 */
public interface TyphoonWindRadiusMapper extends BaseMapperPlus<TyphoonWindRadius, TyphoonWindRadius> {
}

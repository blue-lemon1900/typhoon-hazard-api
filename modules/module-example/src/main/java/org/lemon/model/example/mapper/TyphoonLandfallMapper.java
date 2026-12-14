package org.lemon.model.example.mapper;

import org.lemon.common.mybatis.core.mapper.BaseMapperPlus;
import org.lemon.model.example.domain.TyphoonLandfall;

/**
 * 台风登陆事件明细，一个台风可有多次登陆数据层。
 */
public interface TyphoonLandfallMapper extends BaseMapperPlus<TyphoonLandfall, TyphoonLandfall> {
}

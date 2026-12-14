package org.lemon.model.example.service;

import org.lemon.common.core.domain.PageResult;
import org.lemon.common.mybatis.core.page.PageQuery;
import org.lemon.model.example.domain.bo.TyphoonListBo;
import org.lemon.model.example.domain.vo.TyphoonListVo;

/**
 * 台风列表查询服务。
 */
public interface TyphoonListService {

    /** 分页查询台风及登陆概况，每场台风一条记录。 */
    PageResult<TyphoonListVo> selectPageTyphoonList(TyphoonListBo bo, PageQuery pageQuery);
}

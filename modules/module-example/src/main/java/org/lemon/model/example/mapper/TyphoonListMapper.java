package org.lemon.model.example.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.lemon.common.mybatis.core.mapper.BaseMapperPlus;
import org.lemon.model.example.domain.TyphoonList;
import org.lemon.model.example.domain.bo.TyphoonListBo;
import org.lemon.model.example.domain.vo.TyphoonListVo;

/**
 * 年度台风列表，含未命名的热带气旋数据层。
 */
public interface TyphoonListMapper extends BaseMapperPlus<TyphoonList, TyphoonList> {

    /** 分页查询台风及登陆统计。 */
    Page<TyphoonListVo> selectPageTyphoonList(Page<TyphoonListVo> page, @Param("bo") TyphoonListBo bo);
}

package org.lemon.model.example.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.lemon.common.core.domain.PageResult;
import org.lemon.common.mybatis.core.page.PageQuery;
import org.lemon.model.example.domain.bo.TyphoonListBo;
import org.lemon.model.example.domain.vo.TyphoonListVo;
import org.lemon.model.example.mapper.TyphoonListMapper;
import org.lemon.model.example.service.TyphoonListService;
import org.springframework.stereotype.Service;

/**
 * 台风列表查询服务实现。
 */
@RequiredArgsConstructor
@Service
public class TyphoonListServiceImpl implements TyphoonListService {

    private final TyphoonListMapper listMapper;

    @Override
    public PageResult<TyphoonListVo> selectPageTyphoonList(TyphoonListBo bo, PageQuery pageQuery) {
        Page<TyphoonListVo> page = listMapper.selectPageTyphoonList(pageQuery.build(), bo);
        return PageResult.build(page.getRecords(), page.getTotal());
    }
}

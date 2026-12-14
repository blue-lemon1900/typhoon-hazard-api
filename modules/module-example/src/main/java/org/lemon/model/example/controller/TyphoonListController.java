package org.lemon.model.example.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.lemon.common.core.domain.PageResult;
import org.lemon.common.core.domain.R;
import org.lemon.common.mybatis.core.page.PageQuery;
import org.lemon.common.web.core.BaseController;
import org.lemon.model.example.domain.bo.TyphoonListBo;
import org.lemon.model.example.domain.vo.TyphoonListVo;
import org.lemon.model.example.service.TyphoonListService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 台风列表查询。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/typhoon")
public class TyphoonListController extends BaseController {

    private final TyphoonListService typhoonListService;

    /** 按年份和是否登陆分页查询台风。 */
    @GetMapping("/list")
    public R<PageResult<TyphoonListVo>> list(
        @Validated TyphoonListBo bo,
        @RequestParam(defaultValue = "1") @Min(1) int pageNum,
        @RequestParam(defaultValue = "50") @Min(1) @Max(1000) int pageSize) {
        return R.ok(typhoonListService.selectPageTyphoonList(bo, new PageQuery(pageSize, pageNum)));
    }
}

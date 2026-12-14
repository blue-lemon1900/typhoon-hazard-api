package org.lemon.model.example.domain.bo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 台风列表查询条件，未指定的条件不参与筛选。
 */
@Data
public class TyphoonListBo {

    /** 台风列表所属年份 */
    @Min(value = 1000, message = "年份必须为四位数")
    @Max(value = 9999, message = "年份必须为四位数")
    private Integer year;

    /** 是否至少有一次登陆记录 */
    private Boolean landed;
}

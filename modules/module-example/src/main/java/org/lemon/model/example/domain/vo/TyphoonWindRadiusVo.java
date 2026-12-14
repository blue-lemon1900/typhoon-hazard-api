package org.lemon.model.example.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 实测点各等级风圈的四象限半径。
 */
@Data
public class TyphoonWindRadiusVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 风圈记录主键 */
    private String id;

    /** 风圈风速阈值代码，如 30KTS、50KTS、64KTS，单位为节 */
    private String windCode;

    /** 风圈对应的风力等级，单位为级，未知等级留空 */
    private Short windLevel;

    /** 东北象限风圈半径，单位为千米 */
    private Short radiusNeKm;

    /** 东南象限风圈半径，单位为千米 */
    private Short radiusSeKm;

    /** 西南象限风圈半径，单位为千米 */
    private Short radiusSwKm;

    /** 西北象限风圈半径，单位为千米 */
    private Short radiusNwKm;
}

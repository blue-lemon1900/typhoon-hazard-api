package org.lemon.model.example.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 台风实测轨迹点风圈，每条记录对应一个风速阈值的四象限半径，映射 typhoon.typhoon_wind_radius。
 */
@Data
@TableName(value = "typhoon_wind_radius", schema = "typhoon", autoResultMap = true)
public class TyphoonWindRadius implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 风圈记录主键。未赋值时由 MyBatis-Plus 生成雪花 ID，也可手动传入 UUID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属台风记录主键
     */
    private String typhoonId;

    /**
     * 所属实测轨迹点主键
     */
    private String observationId;

    /**
     * 风圈风速阈值代码，如 30KTS、50KTS、64KTS，单位为节
     */
    private String windCode;

    /**
     * 风圈对应的风力等级，单位为级，未知等级留空
     */
    private Short windLevel;

    /**
     * 东北象限风圈半径，单位为千米
     */
    private Short radiusNeKm;

    /**
     * 东南象限风圈半径，单位为千米
     */
    private Short radiusSeKm;

    /**
     * 西南象限风圈半径，单位为千米
     */
    private Short radiusSwKm;

    /**
     * 西北象限风圈半径，单位为千米
     */
    private Short radiusNwKm;
}

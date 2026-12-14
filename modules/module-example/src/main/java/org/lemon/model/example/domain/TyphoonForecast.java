package org.lemon.model.example.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.StringTypeHandler;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 各机构在不同起报时次发布的台风预报轨迹点，映射 typhoon.typhoon_forecast。
 */
@Data
@TableName(value = "typhoon_forecast", schema = "typhoon", autoResultMap = true)
public class TyphoonForecast implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预报轨迹点主键。未赋值时由 MyBatis-Plus 生成雪花 ID，也可手动传入 UUID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属台风记录主键
     */
    private String typhoonId;

    /**
     * 本次预报所关联的实测轨迹点主键
     */
    private String observationId;

    /**
     * 预报机构代码
     */
    private String agency;

    /**
     * 预报起算时间
     */
    private OffsetDateTime baseTime;

    /**
     * 从起报到预报生效的时长，单位为小时
     */
    private Short leadHours;

    /**
     * 预报对应的目标时间
     */
    private OffsetDateTime validTime;

    /**
     * 预报中心经度，单位为度，保留来源中超过 180 度的经度值
     */
    private BigDecimal longitude;

    /**
     * 预报中心纬度，单位为度，北纬为正
     */
    private BigDecimal latitude;

    /**
     * 预报热带气旋强度等级代码
     */
    private String intensity;

    /**
     * 预报中心气压，单位为百帕
     */
    private BigDecimal pressureHpa;

    /**
     * 预报中心附近最大风速，单位为米每秒
     */
    private BigDecimal windSpeedMs;

    /**
     * 预报中心位置，采用来源经纬度原值，SRID 4326。数据库生成的只读列，读取值为十六进制 EWKB，修改经纬度后需重新查询
     */
    @TableField(value = "geom", jdbcType = JdbcType.OTHER, typeHandler = StringTypeHandler.class,
        insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private String geom;
}

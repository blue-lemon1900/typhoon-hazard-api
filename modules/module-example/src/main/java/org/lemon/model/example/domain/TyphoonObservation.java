package org.lemon.model.example.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.StringTypeHandler;
import org.lemon.model.example.handler.JsonbStringTypeHandler;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 台风实测轨迹点，映射 typhoon.typhoon_observation。
 */
@Data
@TableName(value = "typhoon_observation", schema = "typhoon", autoResultMap = true)
public class TyphoonObservation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 实测轨迹点主键。未赋值时由 MyBatis-Plus 生成雪花 ID，也可手动传入 UUID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属台风记录主键
     */
    private String typhoonId;

    /**
     * 中央气象台实测点标识
     */
    private Long nmcPointId;

    /**
     * 实测时间
     */
    private OffsetDateTime observedAt;

    /**
     * 实测中心经度，单位为度，保留来源中超过 180 度的经度值
     */
    private BigDecimal longitude;

    /**
     * 实测中心纬度，单位为度，北纬为正
     */
    private BigDecimal latitude;

    /**
     * 实测热带气旋强度等级代码
     */
    private String intensity;

    /**
     * 实测中心气压，单位为百帕
     */
    private BigDecimal pressureHpa;

    /**
     * 实测中心附近最大风速，单位为米每秒
     */
    private BigDecimal windSpeedMs;

    /**
     * 台风中心移动方向
     */
    private String moveDirection;

    /**
     * 台风中心移动速度，单位为千米每小时
     */
    private BigDecimal moveSpeedKmh;

    /**
     * 实测风圈原始资料，分级半径见 typhoon_wind_radius
     */
    @TableField(value = "wind_radii", jdbcType = JdbcType.OTHER, typeHandler = JsonbStringTypeHandler.class)
    private String windRadii;

    /**
     * 实况中心位置，采用来源经纬度原值，SRID 4326。数据库生成的只读列，读取值为十六进制 EWKB，修改经纬度后需重新查询
     */
    @TableField(value = "geom", jdbcType = JdbcType.OTHER, typeHandler = StringTypeHandler.class,
        insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private String geom;
}

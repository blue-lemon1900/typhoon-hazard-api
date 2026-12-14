package org.lemon.model.example.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 台风预报轨迹点。
 */
@Data
public class TyphoonForecastVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 预报轨迹点主键 */
    @JsonIgnore
    private String id;

    /** 所属台风记录主键 */
    private String typhoonId;

    /** 本次预报所关联的实测轨迹点主键 */
    private String observationId;

    /** 预报机构代码 */
    private String agency;

    /** 预报起算时间 */
    private OffsetDateTime baseTime;

    /** 从起报到预报生效的时长，单位为小时 */
    private Short leadHours;

    /** 预报对应的目标时间 */
    private OffsetDateTime validTime;

    /** 预报中心经度，单位为度，保留来源中超过 180 度的经度值 */
    @JsonIgnore
    private BigDecimal longitude;

    /** 预报中心纬度，单位为度，北纬为正 */
    @JsonIgnore
    private BigDecimal latitude;

    /** 预报热带气旋强度等级代码 */
    private String intensity;

    /** 预报中心气压，单位为百帕 */
    private Double pressureHpa;

    /** 预报中心附近最大风速，单位为米每秒 */
    private Double windSpeedMs;
}

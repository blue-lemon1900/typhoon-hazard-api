package org.lemon.model.example.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 台风实测轨迹点及风圈。
 */
@Data
public class TyphoonObservationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 实测轨迹点主键，用于查询预报轨迹 */
    @JsonIgnore
    private String id;

    /** 所属台风记录主键 */
    private String typhoonId;

    /** 中央气象台实测点标识 */
    private Long nmcPointId;

    /** 实测时间 */
    private OffsetDateTime observedAt;

    /** 实测中心经度，单位为度，保留来源中超过 180 度的经度值 */
    @JsonIgnore
    private BigDecimal longitude;

    /** 实测中心纬度，单位为度，北纬为正 */
    @JsonIgnore
    private BigDecimal latitude;

    /** 实测热带气旋强度等级代码 */
    private String intensity;

    /** 实测中心气压，单位为百帕 */
    private Double pressureHpa;

    /** 实测中心附近最大风速，单位为米每秒 */
    private Double windSpeedMs;

    /** 台风中心移动方向 */
    private String moveDirection;

    /** 台风中心移动速度，单位为千米每小时 */
    private Double moveSpeedKmh;

    /** 该点的分级风圈，暂无记录时返回空数组 */
    private List<TyphoonWindRadiusVo> windRadii;
}

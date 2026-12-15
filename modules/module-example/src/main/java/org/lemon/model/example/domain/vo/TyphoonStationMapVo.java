package org.lemon.model.example.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

/** 单场台风的站点地图要素，仅查询定位和渲染所需字段。 */
@Data
public class TyphoonStationMapVo {

    /** 站点主键作为 Feature.id，经纬度作为 geometry.coordinates。 */
    @JsonIgnore
    private String stationId;

    @JsonIgnore
    private BigDecimal longitude;

    @JsonIgnore
    private BigDecimal latitude;

    /** 站号，保留前导零 */
    private String stationCode;

    /** 站点名称 */
    private String stationName;

    /** 综合危险性指数 */
    private Double hazardIndex;

    /** 综合危险性指数归一化值，范围 0 至 1，缺失时留空 */
    private Double hazardIndexNormalized;

    /** 综合危险性等级 */
    private Short hazardLevel;

    /** 最高覆盖风圈等级，0 表示未覆盖，null 表示资料不足 */
    private Short maxWindLevel;

    /** 台风中心到站点的最短距离，单位为千米 */
    private Double minDistanceKm;
}

package org.lemon.model.example.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 台风站点影响统计，每场台风对每个站点保留一条最新计算结果，映射 typhoon.typhoon_station_impact。
 */
@Data
@TableName(value = "typhoon_station_impact", schema = "typhoon", autoResultMap = true)
public class TyphoonStationImpact implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 统计记录主键，重算时保持不变。未赋值时由 MyBatis-Plus 生成雪花 ID，也可手动传入 UUID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属台风记录主键，关联 typhoon_list.id
     */
    private String typhoonId;

    /**
     * 站点记录主键，关联 station.id
     */
    private String stationId;

    /**
     * 台风中心沿实测轨迹到站点的最短距离，单位为千米
     */
    private BigDecimal minDistanceKm;

    /**
     * 台风中心最接近站点的估算时刻
     */
    private OffsetDateTime closestAt;

    /**
     * 最接近站点时的台风中心经度，单位为度
     */
    private BigDecimal closestLongitude;

    /**
     * 最接近站点时的台风中心纬度，单位为度
     */
    private BigDecimal closestLatitude;

    /**
     * 最接近站点时的热带气旋强度等级代码
     */
    private String closestIntensity;

    /**
     * 最接近站点时的台风中心气压，单位为百帕
     */
    private BigDecimal closestPressureHpa;

    /**
     * 最接近站点时的台风中心附近最大风速，单位为米每秒
     */
    private BigDecimal closestWindSpeedMs;

    /**
     * 最接近站点时的台风中心移动速度，单位为千米每小时
     */
    private BigDecimal closestMoveSpeedKmh;

    /**
     * 覆盖站点的最高风圈等级，7、10、12 表示风圈等级，0 表示均未覆盖，空值表示无法判定
     */
    private Short maxWindLevel;

    /**
     * 站点受 7 级及以上风圈覆盖的累计小时数，未覆盖为 0，资料不足留空
     */
    @TableField("wind_7_duration_h")
    private BigDecimal wind7DurationH;

    /**
     * 站点受 10 级及以上风圈覆盖的累计小时数，未覆盖为 0，资料不足留空
     */
    @TableField("wind_10_duration_h")
    private BigDecimal wind10DurationH;

    /**
     * 站点受 12 级及以上风圈覆盖的累计小时数，未覆盖为 0，资料不足留空
     */
    @TableField("wind_12_duration_h")
    private BigDecimal wind12DurationH;

    /**
     * 站点首次进入 7 级风圈的估算时刻
     */
    @TableField("wind_7_first_at")
    private OffsetDateTime wind7FirstAt;

    /**
     * 站点最后离开 7 级风圈的估算时刻
     */
    @TableField("wind_7_last_at")
    private OffsetDateTime wind7LastAt;

    /**
     * 站点首次进入 10 级风圈的估算时刻
     */
    @TableField("wind_10_first_at")
    private OffsetDateTime wind10FirstAt;

    /**
     * 站点最后离开 10 级风圈的估算时刻
     */
    @TableField("wind_10_last_at")
    private OffsetDateTime wind10LastAt;

    /**
     * 站点首次进入 12 级风圈的估算时刻
     */
    @TableField("wind_12_first_at")
    private OffsetDateTime wind12FirstAt;

    /**
     * 站点最后离开 12 级风圈的估算时刻
     */
    @TableField("wind_12_last_at")
    private OffsetDateTime wind12LastAt;

    /**
     * 整场台风期间站点所在地的估算最大风速，单位为米每秒
     */
    private BigDecimal estimatedMaxWindSpeedMs;

    /**
     * 站点所在地估算最大风速出现时刻
     */
    private OffsetDateTime estimatedMaxWindAt;

    /**
     * 整场台风期间站点所在地的估算最低气压，单位为百帕
     */
    private BigDecimal estimatedMinPressureHpa;

    /**
     * 站点所在地估算最低气压出现时刻
     */
    private OffsetDateTime estimatedMinPressureAt;

    /**
     * 单场台风对站点的综合危险性指数
     */
    private BigDecimal hazardIndex;

    /**
     * 单场台风各站点综合危险性指数的 Min-Max 归一化值，范围 0 至 1，缺失时留空
     */
    private BigDecimal hazardIndexNormalized;

    /**
     * 单场台风对站点的综合危险性等级
     */
    private Short hazardLevel;

    /**
     * 本场台风参与计算的实测轨迹点数
     */
    private Integer observationCount;

    /**
     * 参与计算的实测轨迹点中有风圈资料的点数，同一点多个等级只计一次
     */
    private Integer windRadiusPointCount;

    /**
     * 当前结果使用的计算算法版本
     */
    private String calculationVersion;

    /**
     * 最近一次计算时间
     */
    @TableField(insertStrategy = FieldStrategy.NOT_NULL)
    private OffsetDateTime calculatedAt;
}

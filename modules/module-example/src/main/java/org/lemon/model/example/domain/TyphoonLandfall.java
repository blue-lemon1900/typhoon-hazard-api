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
 * 台风登陆事件明细，一个台风可有多次登陆，映射 typhoon.typhoon_landfall。
 */
@Data
@TableName(value = "typhoon_landfall", schema = "typhoon", autoResultMap = true)
public class TyphoonLandfall implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 登陆事件主键。未赋值时由 MyBatis-Plus 生成雪花 ID，也可手动传入 UUID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属台风记录主键
     */
    private String typhoonId;

    /**
     * 该台风的登陆序号，从 1 开始
     */
    private Short landfallOrder;

    /**
     * 登陆时间
     */
    private OffsetDateTime landfallAt;

    /**
     * 登陆位置经度，单位为度
     */
    private BigDecimal longitude;

    /**
     * 登陆位置纬度，单位为度，北纬为正
     */
    private BigDecimal latitude;

    /**
     * 登陆省级行政区
     */
    private String province;

    /**
     * 登陆地市
     */
    private String city;

    /**
     * 登陆区县
     */
    private String county;

    /**
     * 来源中的登陆地点名称或描述
     */
    private String locationName;

    /**
     * 登陆时热带气旋强度等级代码
     */
    private String intensity;

    /**
     * 登陆时中心气压，单位为百帕
     */
    private BigDecimal pressureHpa;

    /**
     * 登陆时中心附近最大风速，单位为米每秒
     */
    private BigDecimal windSpeedMs;

    /**
     * 登陆信息来源名称
     */
    private String sourceName;

    /**
     * 登陆信息来源原文或补充说明
     */
    private String sourceDescription;

    /**
     * 登陆位置，SRID 4326。数据库生成的只读列，读取值为十六进制 EWKB，修改经纬度后需重新查询
     */
    @TableField(value = "geom", jdbcType = JdbcType.OTHER, typeHandler = StringTypeHandler.class,
        insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private String geom;
}

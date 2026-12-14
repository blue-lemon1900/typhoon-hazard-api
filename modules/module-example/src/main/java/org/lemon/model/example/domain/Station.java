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

/**
 * 气象站点基础信息，映射 typhoon.station。
 */
@Data
@TableName(value = "station", schema = "typhoon", autoResultMap = true)
public class Station implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 站点记录主键，可传入雪花 ID 或 UUID。ORM 未赋值时生成雪花 ID，直接 SQL 省略主键时由数据库生成 UUIDv7
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 站点编号，保留来源中的前导零
     */
    private String stationCode;

    /**
     * 站点名称
     */
    private String stationName;

    /**
     * 站点经度，单位为度
     */
    private BigDecimal longitude;

    /**
     * 站点纬度，单位为度，北纬为正
     */
    private BigDecimal latitude;

    /**
     * 站点所属省级行政区
     */
    private String province;

    /**
     * 站点所属地市
     */
    private String city;

    /**
     * 站点所属区县
     */
    private String county;

    /**
     * 站点海拔高度，单位为米
     */
    private BigDecimal elevationM;

    /**
     * 站点类型
     */
    private String stationType;

    /**
     * 站点状态，0 表示停用，1 表示启用
     */
    @TableField(insertStrategy = FieldStrategy.NOT_NULL)
    private Short status;

    /**
     * 站点空间位置，SRID 4326。数据库生成的只读列，读取值为十六进制 EWKB，修改经纬度后需重新查询
     */
    @TableField(value = "geom", jdbcType = JdbcType.OTHER, typeHandler = StringTypeHandler.class,
        insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private String geom;
}

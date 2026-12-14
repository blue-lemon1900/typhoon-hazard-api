package org.lemon.model.example.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 年度台风列表，含未命名的热带气旋，映射 typhoon.typhoon_list。
 */
@Data
@TableName(value = "typhoon_list", schema = "typhoon", autoResultMap = true)
public class TyphoonList implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 台风记录主键，可传入雪花 ID 或 UUID。ORM 未赋值时生成雪花 ID，直接 SQL 省略主键时由数据库生成 UUIDv7
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 台风列表所属年份
     */
    private Short listYear;

    /**
     * 中央气象台的台风记录 ID
     */
    private Long nmcId;

    /**
     * 台风英文名称，nameless 表示未命名
     */
    private String nameEn;

    /**
     * 台风中文名称或热带气旋类别
     */
    private String nameZh;

    /**
     * 中央气象台提供的台风编号
     */
    private String sourceCode;

    /**
     * 中央气象台提供的第二组台风编号
     */
    private String secondaryCode;

    /**
     * 中央气象台提供的辅助编号
     */
    private Long auxiliaryNo;

    /**
     * 台风名称的含义
     */
    private String nameMeaning;

    /**
     * 台风状态，0 表示进行中，1 表示已结束
     */
    private Short status;
}

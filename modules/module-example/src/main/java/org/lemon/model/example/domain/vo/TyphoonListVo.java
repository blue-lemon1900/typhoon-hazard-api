package org.lemon.model.example.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 台风列表及登陆概况。
 */
@Data
public class TyphoonListVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 台风主键，用于查询实测轨迹和站点影响 */
    private String id;

    /** 台风列表所属年份 */
    private Short listYear;

    /** 中央气象台的台风记录 ID */
    private Long nmcId;

    /** 台风英文名称，nameless 表示未命名 */
    private String nameEn;

    /** 台风中文名称或热带气旋类别 */
    private String nameZh;

    /** 中央气象台提供的台风编号 */
    private String sourceCode;

    /** 中央气象台提供的第二组台风编号 */
    private String secondaryCode;

    /** 中央气象台提供的辅助编号 */
    private Long auxiliaryNo;

    /** 台风名称的含义 */
    private String nameMeaning;

    /** 台风状态，0 表示进行中，1 表示已结束 */
    private Short status;

    /** 是否有登陆记录 */
    private Boolean landed;

    /** 登陆次数 */
    private Long landfallCount;

    /** 首次登陆时间 */
    private OffsetDateTime firstLandfallAt;
}

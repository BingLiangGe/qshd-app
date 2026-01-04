package com.gizwits.lease.stat.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户每日收入 城市分账
 */
@Data
public class StatUserDayTimepackListDto {
    private Integer Tid; //统计表数据ID
    private String TorderNo;//统计表数据租金单号   用于判断数据是否已插入

    private Integer userId;//用户ID
    private Integer fromType;//租金类型
    private String province;//省份
    private String city;//城市
    private Date validTime;//对应月租卡到期时间
    private String userName;//用户昵称
    private String orderNo;//租金单号
    private BigDecimal money;//每日收入金额
}

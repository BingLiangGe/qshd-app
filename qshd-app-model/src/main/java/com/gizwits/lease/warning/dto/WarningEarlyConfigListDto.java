package com.gizwits.lease.warning.dto;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 预警信息的配置
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@Data
public class WarningEarlyConfigListDto {

    private Integer id;
    private Date ctime;
    private Date utime;
    private Integer isDeleted;
    /**
     * 预警名称
     */
    private String warningName;
    /**
     * 预警类型，内置：1.硬件故障、2.软件故障
     */
    private Integer type;
    /**
     * 预警级别，内置：1.紧急、2.常规
     */
    private Integer level;

    /**
     * 预警的阈值 -- 弃用
     */
    private Double number;

    /**
     * 预警的阈值 -- new
     */
    private String value;

    private String parameter;//参数
    private boolean req;//条件 -- 弃用
    private Integer lockout;//是否锁仓断电
    /**
     * 额外处理人
     */
    private String informUser;
    /**
     * 额外处理人联系方式
     */
    private String informUserMobile;
    /**
     * 消息通知方式 0 全部  1  短信   2 钉钉
     */
    private String msgForm;
    /**
     * 消息通知地址
     */
    private String msgUrl;
    /**
     * 消息预警次数
     */
    private Integer msgCount;
    /**
     * 已处理预警次数
     */
    private Integer msgIsComplet;
    /**
     * 未处理次数
     */
    private Integer msgUntreated;

}

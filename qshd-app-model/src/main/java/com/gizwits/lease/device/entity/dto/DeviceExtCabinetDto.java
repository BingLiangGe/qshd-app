package com.gizwits.lease.device.entity.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.device.entity.DeviceImage;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-17
 */
@Data
public class DeviceExtCabinetDto extends DeviceBaseDto {

    /**
     * 设备序列号
     */
    private String sno;
    /**
     * 柜门数量
     */
    private Integer doors;
    /**
     * 电池数据
     */
    private Integer batterys;
    /**
     * 可还电池数
     */
    private Integer repayAvail;
    /**
     * 可借电池数
     */
    private Integer borrowAvail;
    /**
     * 是否可换
     */
    private Boolean exchangeAvail;

    private Boolean showInClient;

    private String province;

    private String city;

    private String area;

    private String address;

    private Integer type;

    @ApiModelProperty("行政区地址")
    private String region;

    private BigDecimal energy;

    private FeeStandardDto feeStandard;

    private Integer agent_id;

    private Integer validUserCount;

    private String version;

    private String remarks;

    private String iccid;

    private String hwVer;

    private Integer fireDeviceVer;

    private Integer pumpDeviceVersion;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date offlineTime;

    /** 柜子负责人的用户名 */
    private String userName;
    /** 柜子负责人电话 */
    private String mobile;

    private String cabinet2HostAddress;

    /**
     * 柜子出电池电量的阀值
     */
    @TableField("borrow_bar_value")
    private Integer borrowBarValue;

    /**
     * 柜子信号强度
     */
    private String rssi;

    /**
     * 柜子图片url
     */
    private List<String> imgs;

    /** 字符串  用 "," 分割 */
    private String exclusive;

    /** 一代柜；二代柜 */
    private String oneOrTwoCabinet;

    /**
     * 柜子热点状态 0 关；1 开
     */
    private Integer wifiStatus;

}

package com.gizwits.lease.pinorder.entity.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.pinorder.entity.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-11 14:41
 * @Description: ${Description}
 */
@Data
public class PinOrderListPageDto {

    private String orderNo;
    private String remandOrderNo;
    private Date cTime;
    private Date uTime;
    private  String cabinetMac;
    private String cabinetName;
    private Integer pinId;
    private Integer pinKey;
    private Integer pinStatus;
    private String userNickName;
    private Integer userId;
    private String inBarSn;
    private String outBarSn;
    private Integer inOrderStatus;
    private Integer outOrderStatus;
    private boolean online; //0离线 1 在线
    private String inOrderStatusStr;
    private String outOrderStatusStr;
    private Integer inIdx;
    private Integer outIdx;
    private Integer qrCodeType;//0:借用,1:还电,2:换电，
    private String orderTypeDesc; //OrderType.java 1.pin 码在线2.pin 码离线4.二维码在线换电5二维码离线换电
    private String bindOrderNo;//绑定订单号，可为空


}

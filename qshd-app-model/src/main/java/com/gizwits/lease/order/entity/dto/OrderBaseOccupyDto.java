package com.gizwits.lease.order.entity.dto;

import lombok.Data;

import java.util.Date;

/**
 * 占用订单dto
 */
@Data
public class OrderBaseOccupyDto {
    private String batterySn;//条码
    private String orderNo;//订单编号
    private long hour;  //占用时长
    private Date utime; //更新时间
    private String onLine;//是否在线
    private String city; //所在城市
    private String latestLocation;//最新位置
    private String relatedParty;//关联人
    private String moble;//联系电话
    private String mac;
    private String barCode; //如果上面的条码为空  取这个条码
    private String batteryStatus;   //电池当前状态
    private String depositType;     //押金类型



    private Date ctime;//订单创建时间
    private String mobile;//用户手机号码
    private String nickname;//微信名称
    private String serviceModeName;//服务地址
    private Integer onlineStatus;//在线状态
    private String gizDid;//机智云唯一id

    private Integer userId;//用户id
    private Integer shortStatus;//是否发送短信
    private String companyNmae; //企业名称




    @Override
    public String toString() {
        return "OrderBaseOccupyDto{" +
                "batterySn='" + batterySn + '\'' +
                ", orderNo='" + orderNo + '\'' +
                ", hour=" + hour +
                ", utime=" + utime +
                ", onLine=" + onLine +
                ", city='" + city + '\'' +
                ", latestLocation='" + latestLocation + '\'' +
                ", relatedParty='" + relatedParty + '\'' +
                ", moble='" + moble + '\'' +
                '}';
    }
}

package com.gizwits.lease.device.cabinet2;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-16 10:55
 * @Description: 小程序请求二维码的传参类型qrCodeOrder
 */
public class WidgetQrCodeDto{

    Integer requestQrCodeType;  //requestQrCodeType 0:代表借电，1:代表换电，2:代表还电  >>>>当前项目只支持1换电！！
    //订单号
    @NotNull
    private String orderNo;
    //private String returnOrderNum;//用于查询柜子是否上报了该订单号的二维码结果


    public Integer getRequestQrCodeType() {
        return requestQrCodeType;
    }

    public void setRequestQrCodeType(Integer requestQrCodeType) {
        this.requestQrCodeType = requestQrCodeType;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
}

package com.gizwits.lease.meituan.dto.offline;


/**
 * copyright (c), 2018-2019, 骑士换电
 * filename: 线下退款-提交申请
 * author:   fuzball
 * date:     2019/12/26 16:33
 * description: 线下退款-H5页面提交申请参数给财务审批
 * history:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundOfflineResultFindDto {

    //美团骑⼠标识

    private String mtDriverId;

    private String refundNo;//退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）

    private String tradeNo;//美团侧订单号


    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public String getRefundNo() {
        return refundNo;
    }

    public void setRefundNo(String refundNo) {
        this.refundNo = refundNo;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    @Override
    public String toString() {
        return "RefundOfflineResultFindDto{" +
                "mtDriverId='" + mtDriverId + '\'' +
                ", refundNo='" + refundNo + '\'' +
                ", tradeNo='" + tradeNo + '\'' +
                '}';
    }
}


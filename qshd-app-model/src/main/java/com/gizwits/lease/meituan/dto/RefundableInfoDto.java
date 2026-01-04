package com.gizwits.lease.meituan.dto;

import java.util.List;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: 查询可退款信息（美团侧缴纳部分）返回数据内容
 * Author:   fuzball
 * Date:     2019/12/26 16:33
 * Description: 美团查询可退款信息
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundableInfoDto {
    //美团骑⼠标识
    private String mtDriverId;

    //申请退款的交易单号和类型List<RefundItemParam> 结果的就送字符串
    private List<RefundItem> refundItems;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public List<RefundItem> getRefundItems() {
        return refundItems;
    }

    public void setRefundItems(List<RefundItem> refundItems) {
        this.refundItems = refundItems;
    }

    public static class RefundItem{
        //美团侧订单号
       private String tradeNo;
        //是否可退 1可退 0不可退
        private int refundable = 0;
        //退款⾦额
        private double refundValue = 0;
        //1押⾦ 2租⾦
        private int refundType = 1;
        //是否全部退款1 全部退 0 部分退
        private int isAll = 0;
        //退款说明，解释
        private String refundDesc;

        public String getTradeNo() {
            return tradeNo;
        }

        public void setTradeNo(String tradeNo) {
            this.tradeNo = tradeNo;
        }

        public int getRefundable() {
            return refundable;
        }

        public void setRefundable(int refundable) {
            this.refundable = refundable;
        }

        public double getRefundValue() {
            return refundValue;
        }

        public void setRefundValue(double refundValue) {
            this.refundValue = refundValue;
        }

        public int getIsAll() {
            return isAll;
        }

        public void setIsAll(int isAll) {
            this.isAll = isAll;
        }

        public String getRefundDesc() {
            return refundDesc;
        }

        public void setRefundDesc(String refundDesc) {
            this.refundDesc = refundDesc;
        }

        public int getRefundType() {
            return refundType;
        }

        public void setRefundType(int refundType) {
            this.refundType = refundType;
        }
    }
}


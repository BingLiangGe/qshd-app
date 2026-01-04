package com.gizwits.lease.meituan.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: 查询供应商申请退款结果
 * Author:   fuzball
 * Date:     2019/12/26 16:33
 * Description: 查询供应商申请退款结果
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundFindResultDto {

    //美团骑⼠标识
    @NotNull
    private String mtDriverId;

    private List<RefundItem> refundItemList;//需要退款的⽀付单号及对应退款⾦额（美团侧根据该退款明细发起退款）

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public List<RefundItem> getRefundItemList() {
        return refundItemList;
    }

    public void setRefundItemList(List<RefundItem> refundItemList) {
        this.refundItemList = refundItemList;
    }

    @Override
    public String toString() {
        return "RefundFindResultDto{" +
                "mtDriverId='" + mtDriverId + '\'' +
                ", refundItemList=" + refundItemList.toString() +
                '}';
    }


    public static class RefundItem {
        @NotNull
        private String refundNo;//退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）
        private int refundable = 0;//是否可退 1可退 0不可退
        @NotNull
        private String tradeNo;//美团侧订单号
        private double refundValue =0;//退款⾦额
        private int refundType = 1;//退款类型1 押⾦ 2 租⾦
        private int isAll = 0;//是否全部退款1 全部退 0 部分退
        private String desc;//退款描述

        public String getRefundNo() {
            return refundNo;
        }

        public void setRefundNo(String refundNo) {
            this.refundNo = refundNo;
        }

        public int getRefundable() {
            return refundable;
        }

        public void setRefundable(int refundable) {
            this.refundable = refundable;
        }

        public String getTradeNo() {
            return tradeNo;
        }

        public void setTradeNo(String tradeNo) {
            this.tradeNo = tradeNo;
        }

        public double getRefundValue() {
            return refundValue;
        }

        public void setRefundValue(double refundValue) {
            this.refundValue = refundValue;
        }

        public int getRefundType() {
            return refundType;
        }

        public void setRefundType(int refundType) {
            this.refundType = refundType;
        }

        public int getIsAll() {
            return isAll;
        }

        public void setIsAll(int isAll) {
            this.isAll = isAll;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        @Override
        public String toString() {
            return "refundItems{" +
                    "refundNo='" + refundNo + '\'' +
                    ", refundable=" + refundable +
                    ", tradeNo='" + tradeNo + '\'' +
                    ", refundValue=" + refundValue +
                    ", refundType=" + refundType +
                    ", isAll=" + isAll +
                    ", desc='" + desc + '\'' +
                    '}';
        }
    }
}


package com.gizwits.lease.meituan.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: 美团侧申请供应商侧退款--请求参数
 * Author:   fuzball
 * Date:     2019/12/30 11:34
 * Description: 美团侧申请供应商侧退款（供应商完成校验和租期/押⾦状态的变更）
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundapplyqueryDto {
    //美团骑⼠标识
    private String mtDriverId;
    //美团侧可退款总⾦额,单位：元
    private double totalRefundValue;
    //申请退款的交易单号和类型List<RefundItemParam> 结果的就送字符串
    private List<refundItems> refundItems;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public double getTotalRefundValue() {
        return totalRefundValue;
    }

    public void setTotalRefundValue(double totalRefundValue) {
        this.totalRefundValue = totalRefundValue;
    }

    public List<RefundapplyqueryDto.refundItems> getRefundItems() {
        return refundItems;
    }

    public void setRefundItems(List<RefundapplyqueryDto.refundItems> refundItems) {
        this.refundItems = refundItems;
    }

    //需要退款的⽀付单号及对应退款⾦额
    public static class refundItems {
        @NotNull
        private String refundNo;//退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）
        @NotNull
        private String tradeNo;//美团侧订单号
        @NotNull
        private double refundValue = 0;//退款⾦额

        private int type = 1;//退款类型1 押⾦ 2 租⾦
        private int isAll = 0;//是否全部退款1 全部退 0 部分退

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

        public double getRefundValue() {
            return refundValue;
        }

        public void setRefundValue(double refundValue) {
            this.refundValue = refundValue;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getIsAll() {
            return isAll;
        }

        public void setIsAll(int isAll) {
            this.isAll = isAll;
        }
    }
}

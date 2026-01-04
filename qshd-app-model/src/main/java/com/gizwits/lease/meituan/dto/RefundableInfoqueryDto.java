package com.gizwits.lease.meituan.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: 查询可退款信息（美团侧缴纳部分）传参部分
 * Author:   fuzball
 * Date:     2019/12/26 16:33
 * Description: 美团查询可退款信息
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundableInfoqueryDto {

    //美团骑⼠标识
    @NotNull
    private String mtDriverId;

    private List<RefundItemParam> refundItems;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public List<RefundItemParam> getRefundItems() {
        return refundItems;
    }

    public void setRefundItems(List<RefundItemParam> refundItems) {
        this.refundItems = refundItems;
    }


    public static class RefundItemParam {
        //美团侧订单号
        @NotNull
       private String tradeNo;
        //退款类型1 押⾦ 2 租⾦
       private int refundType = 1;

        public String getTradeNo() {
            return tradeNo;
        }

        public void setTradeNo(String tradeNo) {
            this.tradeNo = tradeNo;
        }

        public int getRefundType() {
            return refundType;
        }

        public void setRefundType(int refundType) {
            this.refundType = refundType;
        }

    }
}


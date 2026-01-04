package com.gizwits.lease.meituan.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: 查询供应商申请退款结果，
 * Author:   fuzball
 * Date:     2019/12/26 16:33
 * Description: 查询供应商申请退款结果，当调⽤“美团侧申请供应商侧退款”接⼝超时情况下，调⽤该接⼝查询申请结果。
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundapplyResultQueryDto {

    //美团骑⼠标识
    @NotNull
    private String mtDriverId;
    @NotNull
    private String refundNoList;//退款单号⽤逗号做⻛格符 ，例如:refundNo1,refunNo2


    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public String getRefundNoList() {
        return refundNoList;
    }

    public void setRefundNoList(String refundNoList) {
        this.refundNoList = refundNoList;
    }
}


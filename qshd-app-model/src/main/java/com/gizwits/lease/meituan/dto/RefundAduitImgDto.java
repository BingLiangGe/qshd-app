package com.gizwits.lease.meituan.dto;

import java.io.Serializable;

/**
 * Copyright (C), 2018-2020, 骑士换电
 * FileName: RefundAduitImgDto
 * Author:   fuzball
 * Date:     2020/1/11 15:38
 * Description: 查看财务审核上传的图片
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class RefundAduitImgDto implements Serializable {
    private Integer mtRefundId;
    private Integer type;
    private Integer imgId;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getImgId() {
        return imgId;
    }

    public void setImgId(Integer imgId) {
        this.imgId = imgId;
    }

    public Integer getMtRefundId() {
        return mtRefundId;
    }

    public void setMtRefundId(Integer mtRefundId) {
        this.mtRefundId = mtRefundId;
    }
}

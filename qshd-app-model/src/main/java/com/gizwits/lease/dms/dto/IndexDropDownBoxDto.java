package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * dms首页查询下拉框数据
 */
@Data
public class IndexDropDownBoxDto {

    /** 商家名称 */
    private String merchantName;

    /** 商户类型 0 供货商（供货商/租赁商） 1 代理商/运营商 */
    /** 商户类型 0 供货商（供货商/租赁商） 1 代理商  2 运营商 */
    private Integer type;

    /** 商户Id */
    private Integer merchantId ;

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Integer merchantId) {
        this.merchantId = merchantId;
    }
}

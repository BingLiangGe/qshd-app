package com.gizwits.lease.weixin.dto;

import org.hibernate.validator.constraints.NotBlank;

/**
 * @author yuqing
 * @date 2018-04-20
 */
public class WXDecryptionDto {

    @NotBlank
    String openid;

    @NotBlank
    String encryptedData;

    @NotBlank
    String iv;

    String appId;

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getEncryptedData() {
        return encryptedData;
    }

    public void setEncryptedData(String encryptedData) {
        this.encryptedData = encryptedData;
    }

    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }
}

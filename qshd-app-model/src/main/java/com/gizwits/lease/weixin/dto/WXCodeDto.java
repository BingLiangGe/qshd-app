package com.gizwits.lease.weixin.dto;

public class WXCodeDto {
    private String code;

    private String appId;

    private WXUserInfoDto userInfo;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public WXUserInfoDto getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(WXUserInfoDto userInfo) {
        this.userInfo = userInfo;
    }
}

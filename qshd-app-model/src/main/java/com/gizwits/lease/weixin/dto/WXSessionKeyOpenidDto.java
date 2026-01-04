package com.gizwits.lease.weixin.dto;

/**
 * @author yuqing
 * @date 2018-04-20
 */
public class WXSessionKeyOpenidDto {

    private String sessionKey;

    private String openid;

    public String getSessionKey() {
        return sessionKey;
    }

    public void setSessionKey(String sessionKey) {
        this.sessionKey = sessionKey;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }
}

package com.gizwits.lease.dms.dto;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.weixin.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-03 11:43
 * @Description: ${Description}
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

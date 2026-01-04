package com.gizwits.lease.weixin.dto;

import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.entity.User;
import io.swagger.models.auth.In;

public class WXOpenidDto {
    private String openid;

    private TokenDto token;

    private Integer userId;

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public TokenDto getToken() {
        return token;
    }

    public void setToken(TokenDto token) {
        this.token = token;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}

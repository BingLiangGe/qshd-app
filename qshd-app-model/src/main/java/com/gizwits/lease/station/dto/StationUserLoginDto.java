package com.gizwits.lease.station.dto;

import com.gizwits.boot.validators.Mobile;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 微信用户登录Dto
 * Created by zsy on 2019/5/24.
 */
public class StationUserLoginDto implements Serializable{
    @NotBlank(message ="请输入手机号码!")
//    @Mobile
    private String mobile ;

//    @NotBlank(message ="请输入验证码!")
    private String code;

    /** 兼容老数据 */
    /** 微信openid */
    private String openid;

    /** 微信用户图像 */
    private String imageUrl;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}

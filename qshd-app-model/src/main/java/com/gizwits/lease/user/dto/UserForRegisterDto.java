package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 用户注册Dto
 * Created by yinhui on 2017/8/11.
 */
public class UserForRegisterDto implements Serializable {
    /**
     *  手机号
     */
    @NotBlank
    private String mobile;
    /**
     * 短信验证码
     */
    @NotBlank
    private String message;

    /**图形验证码*/
    private String pictureCode;
    /**图形验证码id*/
    private String pictureId;
    /**
     * 密码
     */
//    @NotBlank
    @Pattern(regexp = "^[0-9a-zA-Z\\-_%`~!@#\\u0024\\u005E&\\u002A\\u0028\\u0029\\u002B=]+$", message = "参数格式错误")
    @Length(min = 6, max = 18)
    private String password;
    /**
     * 微信
     */
    private String WeChatUnionId;
    /**
     * 支付宝
     */
    private String alipayUnionid;
    /**
     * 新浪
     */
    private String sinaUnionid;
    /**
     * 百度
     */
    private String baiduUniond;
    /**
     * 推荐人ID或手机号
     */
    private String oldUserIdOrMobile;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPictureCode() { return pictureCode; }

    public void setPictureCode(String pictureCode) { this.pictureCode = pictureCode; }

    public String getMessage() {return message;}

    public void setMessage(String message) {this.message = message;}

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getWeChatUnionId() {
        return WeChatUnionId;
    }

    public void setWeChatUnionId(String weChatUnionId) {
        WeChatUnionId = weChatUnionId;
    }

    public String getAlipayUnionid() {
        return alipayUnionid;
    }

    public void setAlipayUnionid(String alipayUnionid) {
        this.alipayUnionid = alipayUnionid;
    }

    public String getSinaUnionid() {
        return sinaUnionid;
    }

    public void setSinaUnionid(String sinaUnionid) {
        this.sinaUnionid = sinaUnionid;
    }

    public String getBaiduUniond() {
        return baiduUniond;
    }

    public void setBaiduUniond(String baiduUniond) {
        this.baiduUniond = baiduUniond;
    }

    public String getPictureId() { return pictureId; }

    public void setPictureId(String pictureId) { this.pictureId = pictureId; }

    public String getOldUserIdOrMobile() {
        return oldUserIdOrMobile;
    }

    public void setOldUserIdOrMobile(String oldUserIdOrMobile) {
        this.oldUserIdOrMobile = oldUserIdOrMobile;
    }
}

package com.gizwits.lease.dms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.dms.user.entity.DmsUser;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.beans.BeanUtils;

import java.util.Date;

/**
 * Dto - 用户详情
 *
 * @author lilh
 * @date 2017/8/2 17:46
 */
public class UserForDetailDto {

    private Integer id;

    /** 头像地址 */
    private String avatar;

    /** 昵称 */
    private String nickname;

    /** 省 */
    private String province;

    /** 市 */
    private String city;

    /** province + city */
    private String region;

    /** 性别 */
    private Integer gender;

    /** 性别描述 */
    private String genderDesc;

    /** 手机号 */
    private String mobile;
    /**账号*/
    private String account;

    /** 微信openid */
    private String openid;

    /** 账户余额 **/
    private Double balance;
    /**钱包余额*/
    private Double baleace;

    /** 授权时间 */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date authorizationTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date moveInBlackTime;

    private String wxOpenId;
    private String wxNickname;
    private String tencentOpenid;
    private String tencentNickname;

    @ApiModelProperty("注册时间")
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date ctime;

    @ApiModelProperty("最后一次登录时间")
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date lastLoginTime;

    public String getWxOpenId() {
        return wxOpenId;
    }

    public void setWxOpenId(String wxOpenId) {
        this.wxOpenId = wxOpenId;
    }

    public String getWxNickname() {
        return wxNickname;
    }

    public void setWxNickname(String wxNickname) {
        this.wxNickname = wxNickname;
    }

    public String getTencentOpenid() {
        return tencentOpenid;
    }

    public void setTencentOpenid(String tencentOpenid) {
        this.tencentOpenid = tencentOpenid;
    }

    public String getTencentNickname() {
        return tencentNickname;
    }

    public void setTencentNickname(String tencentNickname) {
        this.tencentNickname = tencentNickname;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public UserForDetailDto(DmsUser user) {
        BeanUtils.copyProperties(user, this);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getGenderDesc() {
        return genderDesc;
    }

    public void setGenderDesc(String genderDesc) {
        this.genderDesc = genderDesc;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getOpenId() {
        return openid;
    }

    public void setOpenid(String openId) {
        this.openid = openId;
    }

    public Date getAuthorizationTime() {
        return authorizationTime;
    }

    public void setAuthorizationTime(Date authorizationTime) {
        this.authorizationTime = authorizationTime;
    }

    public Date getMoveInBlackTime() {
        return moveInBlackTime;
    }

    public void setMoveInBlackTime(Date moveInBlackTime) {
        this.moveInBlackTime = moveInBlackTime;
    }

    public Double getBaleace() {return baleace;}

    public void setBaleace(Double baleace) {this.baleace = baleace;}

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = this.mobile;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }
}

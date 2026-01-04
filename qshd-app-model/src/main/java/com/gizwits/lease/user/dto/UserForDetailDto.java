package com.gizwits.lease.user.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.user.entity.User;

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
    /**
     * 绑定企业ID
     **/
    private Integer companyId;
    /**
     * 绑定企业名称
     **/
    private String companyName;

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

    /** 押金类型 0,无押金；1，自费；2，企业代缴； */
    private Integer depositType;
    private String depositTypeDesc;

    /** 认证类型 1 已认证  0 （可能为null） 未认证 */
    private Integer authenticationType;

    /** 身份证号*/
    private String cardNo;
    /** 姓名 */
    private String name;
    /** 实名认证时间 */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date realNameTime;

    /** 移入黑名单原因 */
    private String reason;
    /**
     * 设备品牌
     */
    private String mBrand;
    /**
     * 设备型号
     */
    private String mModel;
    /**
     * 系统版本
     */
    private String mSystemVersion;
    /**
     * 微信版本号
     */
    private String mWxVersion;
    /**
     * 设备像素比
     */
    private String mPixelRatio;
    /**
     * 屏幕分辨率
     */
    private String mScreen;
    /**
     * 设备性能等级（仅Android小游戏）。取值为：-2 或 0（该设备无法运行小游戏），-1（性能未知），>=1（设备性能值，该值越高，设备性能越好，目前最高不到50）
     */
    private String mBenchmarkLevel;
    /**
     * 地理位置的系统开关
     */
    private String mLocationEnabled;
    /**
     * 允许微信使用定位的开关
     */
    private String mLocationAuthorized;


    /**
     * 用户积分等级
     */
    private Integer lv;

    /**
     * 积分头衔
     */
    private String title;

    /**
     * 用户可用积分
     */
    private Integer availableIntegral;

    /**
     * 手动拉黑用户是否扣除积分
     */
    private boolean laheiIntegral;

    public Integer getDepositType() {
        return depositType;
    }

    public void setDepositType(Integer depositType) {
        this.depositType = depositType;
    }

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

    public UserForDetailDto(User user) {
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

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setDepositTypeDesc(String depositTypeDesc) {
        this.depositTypeDesc = depositTypeDesc;
    }

    public String getDepositTypeDesc() {
        return depositTypeDesc;
    }

    public Integer getAuthenticationType() {
        return authenticationType;
    }

    public void setAuthenticationType(Integer authenticationType) {
        this.authenticationType = authenticationType;
    }

    public String getOpenid() {
        return openid;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getRealNameTime() {
        return realNameTime;
    }

    public void setRealNameTime(Date realNameTime) {
        this.realNameTime = realNameTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getmBrand() {
        return mBrand;
    }

    public void setmBrand(String mBrand) {
        this.mBrand = mBrand;
    }

    public String getmModel() {
        return mModel;
    }

    public void setmModel(String mModel) {
        this.mModel = mModel;
    }

    public String getmSystemVersion() {
        return mSystemVersion;
    }

    public void setmSystemVersion(String mSystemVersion) {
        this.mSystemVersion = mSystemVersion;
    }

    public String getmWxVersion() {
        return mWxVersion;
    }

    public void setmWxVersion(String mWxVersion) {
        this.mWxVersion = mWxVersion;
    }

    public String getmPixelRatio() {
        return mPixelRatio;
    }

    public void setmPixelRatio(String mPixelRatio) {
        this.mPixelRatio = mPixelRatio;
    }

    public String getmScreen() {
        return mScreen;
    }

    public void setmScreen(String mScreen) {
        this.mScreen = mScreen;
    }

    public String getmBenchmarkLevel() {
        return mBenchmarkLevel;
    }

    public void setmBenchmarkLevel(String mBenchmarkLevel) {
        this.mBenchmarkLevel = mBenchmarkLevel;
    }

    public String getmLocationEnabled() {
        return mLocationEnabled;
    }

    public void setmLocationEnabled(String mLocationEnabled) {
        this.mLocationEnabled = mLocationEnabled;
    }

    public String getmLocationAuthorized() {
        return mLocationAuthorized;
    }

    public void setmLocationAuthorized(String mLocationAuthorized) {
        this.mLocationAuthorized = mLocationAuthorized;
    }

    public Integer getLv() {
        return lv;
    }

    public void setLv(Integer lv) {
        this.lv = lv;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getAvailableIntegral() {
        return availableIntegral;
    }

    public void setAvailableIntegral(Integer availableIntegral) {
        this.availableIntegral = availableIntegral;
    }

    public boolean isLaheiIntegral() {
        return laheiIntegral;
    }

    public void setLaheiIntegral(boolean laheiIntegral) {
        this.laheiIntegral = laheiIntegral;
    }
}

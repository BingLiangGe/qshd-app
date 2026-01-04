package com.gizwits.lease.user.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import java.io.Serializable;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能
 * </p>
 *
 * @author fuzball
 * @since 2020-05-14
 */
public class User extends Model<User> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键,
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 用户名
     */
	private String username;
    /**
     * 美团用户ID标识
     */
	@TableField("mt_driver_id")
	private String mtDriverId;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 别名
     */
	private String nickname;
    /**
     * 第三方开发平台ID
     */
	private String openid;
    /**
     * 第三方平台,1:微信 2:支付宝 3:百度 4:新浪
     */
	@TableField("third_party")
	private Integer thirdParty;
    /**
     * 是否已经设置密码 0 未设置 1 已设置
     */
	@TableField("is_set_password")
	private Integer isSetPassword;
    /**
     * 密码
     */
	private String password;
    /**
     * 手机,绑定时程序上控制唯一
     */
	private String mobile;
    /**
     * 电子邮件,绑定时程序上控制唯一
     */
	private String email;
    /**
     * 性别
     */
	private Integer gender;
    /**
     * 头像地址
     */
	private String avatar;
    /**
     * 生日
     */
	private Date birthday;
    /**
     * 所属省份
     */
	private String province;
    /**
     * 所属城市
     */
	private String city;
    /**
     * 详细地址
     */
	private String address;
    /**
     * 备注
     */
	private String remark;
    /**
     * 微信用户所属运营商用户ID
     */
	@TableField("sys_user_id")
	private Integer sysUserId;
    /**
     * 用户状态,1:正常 2:黑名单 
     */
	private Integer status;
    /**
     * 移入黑名单时间
     */
	@TableField("move_in_black_time")
	private Date moveInBlackTime;
    /**
     * 移出黑名单时间
     */
	@TableField("move_out_black_time")
	private Date moveOutBlackTime;
    /**
     * 授权时间
     */
	@TableField("authorization_time")
	private Date authorizationTime;
    /**
     * 支付宝用户ID
     */
	@TableField("alipay_unionid")
	private String alipayUnionid;
    /**
     * 微博用户ID
     */
	@TableField("sina_unionid")
	private String sinaUnionid;
    /**
     * 百度用户ID
     */
	@TableField("baidu_unionid")
	private String baiduUnionid;
    /**
     * 验证码
     */
	private String code;
	@TableField("wx_id")
	private String wxId;
    /**
     * 腾讯用户ID
     */
	@TableField("tencent_unionid")
	private String tencentUnionid;
    /**
     * 腾讯用户昵称
     */
	@TableField("tencent_nickname")
	private String tencentNickname;
    /**
     * 微信用户昵称
     */
	@TableField("wx_nickname")
	private String wxNickname;
    /**
     * 用户信息状态 1:由用户编辑的用户信息 2:从第三方获取的用户信息
     */
	@TableField("info_state")
	private Integer infoState;
    /**
     * 最后一次登录时间
     */
	@TableField("last_login_time")
	private Date lastLoginTime;
    /**
     * 是否删除：0未删除 1已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;
    /**
     * 绑定企业ID
     */
	@TableField("company_id")
	private Integer companyId;
    /**
     * 绑定企业名称
     */
	@TableField("company_name")
	private String companyName;
    /**
     * 身份证号码
     */
	@TableField("card_no")
	private String cardNo;
    /**
     * 姓名
     */
	private String name;
    /**
     * 实名认证类型 1 已认证  0 未认证
     */
	@TableField("authentication_type")
	private Integer authenticationType;
    /**
     * 实名认证时间
     */
	@TableField("real_name_time")
	private Date realNameTime;
    /**
     * 设备品牌
     */
	@TableField("m_brand")
	private String mBrand;
    /**
     * 设备型号
     */
	@TableField("m_model")
	private String mModel;
    /**
     * 系统版本
     */
	@TableField("m_system_version")
	private String mSystemVersion;
    /**
     * 微信版本号
     */
	@TableField("m_wx_version")
	private String mWxVersion;
    /**
     * 设备像素比
     */
	@TableField("m_pixel_ratio")
	private String mPixelRatio;
    /**
     * 屏幕分辨率
     */
	@TableField("m_screen")
	private String mScreen;
    /**
     * 设备性能等级（仅Android小游戏）。取值为：-2 或 0（该设备无法运行小游戏），-1（性能未知），>=1（设备性能值，该值越高，设备性能越好，目前最高不到50）
     */
	@TableField("m_benchmark_level")
	private String mBenchmarkLevel;
    /**
     * 地理位置的系统开关
     */
	@TableField("m_location_enabled")
	private String mLocationEnabled;
    /**
     * 允许微信使用定位的开关
     */
	@TableField("m_location_authorized")
	private String mLocationAuthorized;
    /**
     * 用户历史累计积分
     */
	@TableField("history_integra")
	private Integer historyIntegra;
    /**
     * 用户可用积分
     */
	@TableField("available_integral")
	private Integer availableIntegral;
    /**
     * 拉黑是否扣除积分
     */
	@TableField("lahei_integral")
	private boolean laheiIntegral;
    /**
     * 推荐人ID
     */
	@TableField("inviter_id")
	private Integer inviterId;
    /**
     * 个推绑定设备ID
     */
	@TableField("getui_clientid")
	private String getuiClientid;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getMtDriverId() {
		return mtDriverId;
	}

	public void setMtDriverId(String mtDriverId) {
		this.mtDriverId = mtDriverId;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public String getOpenid() {
		return openid;
	}

	public void setOpenid(String openid) {
		this.openid = openid;
	}

	public Integer getThirdParty() {
		return thirdParty;
	}

	public void setThirdParty(Integer thirdParty) {
		this.thirdParty = thirdParty;
	}

	public Integer getIsSetPassword() {
		return isSetPassword;
	}

	public void setIsSetPassword(Integer isSetPassword) {
		this.isSetPassword = isSetPassword;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Integer getGender() {
		return gender;
	}

	public void setGender(Integer gender) {
		this.gender = gender;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public Date getBirthday() {
		return birthday;
	}

	public void setBirthday(Date birthday) {
		this.birthday = birthday;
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

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Date getMoveInBlackTime() {
		return moveInBlackTime;
	}

	public void setMoveInBlackTime(Date moveInBlackTime) {
		this.moveInBlackTime = moveInBlackTime;
	}

	public Date getMoveOutBlackTime() {
		return moveOutBlackTime;
	}

	public void setMoveOutBlackTime(Date moveOutBlackTime) {
		this.moveOutBlackTime = moveOutBlackTime;
	}

	public Date getAuthorizationTime() {
		return authorizationTime;
	}

	public void setAuthorizationTime(Date authorizationTime) {
		this.authorizationTime = authorizationTime;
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

	public String getBaiduUnionid() {
		return baiduUnionid;
	}

	public void setBaiduUnionid(String baiduUnionid) {
		this.baiduUnionid = baiduUnionid;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getWxId() {
		return wxId;
	}

	public void setWxId(String wxId) {
		this.wxId = wxId;
	}

	public String getTencentUnionid() {
		return tencentUnionid;
	}

	public void setTencentUnionid(String tencentUnionid) {
		this.tencentUnionid = tencentUnionid;
	}

	public String getTencentNickname() {
		return tencentNickname;
	}

	public void setTencentNickname(String tencentNickname) {
		this.tencentNickname = tencentNickname;
	}

	public String getWxNickname() {
		return wxNickname;
	}

	public void setWxNickname(String wxNickname) {
		this.wxNickname = wxNickname;
	}

	public Integer getInfoState() {
		return infoState;
	}

	public void setInfoState(Integer infoState) {
		this.infoState = infoState;
	}

	public Date getLastLoginTime() {
		return lastLoginTime;
	}

	public void setLastLoginTime(Date lastLoginTime) {
		this.lastLoginTime = lastLoginTime;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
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

	public Integer getAuthenticationType() {
		return authenticationType;
	}

	public void setAuthenticationType(Integer authenticationType) {
		this.authenticationType = authenticationType;
	}

	public Date getRealNameTime() {
		return realNameTime;
	}

	public void setRealNameTime(Date realNameTime) {
		this.realNameTime = realNameTime;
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

	public Integer getHistoryIntegra() {
		return historyIntegra;
	}

	public void setHistoryIntegra(Integer historyIntegra) {
		this.historyIntegra = historyIntegra;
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

	public Integer getInviterId() {
		return inviterId;
	}

	public void setInviterId(Integer inviterId) {
		this.inviterId = inviterId;
	}

	public String getGetuiClientid() {
		return getuiClientid;
	}

	public void setGetuiClientid(String getuiClientid) {
		this.getuiClientid = getuiClientid;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}

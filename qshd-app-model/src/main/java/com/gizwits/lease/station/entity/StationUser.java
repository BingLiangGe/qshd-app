package com.gizwits.lease.station.entity;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 站长用户表
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
@TableName("station_user")
public class StationUser extends Model<StationUser> {

    private static final long serialVersionUID = 1L;

    /**
     * 用户id  起始值 10000001  （避免和用户表冲突）
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 用户姓名
     */
	private String name;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 修改时间
     */
	private Date utime;
    /**
     * 手机号
     */
	private String mobile;
    /**
     * 身份证号码
     */
	@TableField(" card_no")
	private String  cardNo;
    /**
     * 站点名称
     */
	@TableField("station_name")
	private String stationName;
    /**
     * 站点id
     */
	@TableField("station_id")
	private String stationId;
    /**
     * 审核状态 0 未审核  1 启用 2 禁用
     */
	private Integer status;
    /**
     * 最后一次登录时间
     */
	@TableField("last_login_time")
	private Date lastLoginTime;
    /**
     * 图像地址
     */
	@TableField("avatar")
	private String avatar;

	/**
	 * 返利
	 */
	private BigDecimal rebate;

	/**
	 * 历史返利
	 */
	@TableField("historical_rebate")
	private BigDecimal historicalRebate;

	/** 审核时间 */
	@TableField("audit_time")
	private Date auditTime;

	/**
	 * 微信小程序邀请码
	 */
	private String invitationCode;

	/** 微信openid */
	private String openid;

	/** 微信用户图像 */
	private String imageUrl;

	/** 地区 */
	private String city;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getCardNo() {
		return  cardNo;
	}

	public void setCardNo(String  cardNo) {
		this. cardNo =  cardNo;
	}

	public String getStationName() {
		return stationName;
	}

	public void setStationName(String stationName) {
		this.stationName = stationName;
	}

	public String getStationId() {
		return stationId;
	}

	public void setStationId(String stationId) {
		this.stationId = stationId;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Date getLastLoginTime() {
		return lastLoginTime;
	}

	public void setLastLoginTime(Date lastLoginTime) {
		this.lastLoginTime = lastLoginTime;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public BigDecimal getRebate() {
		return rebate;
	}

	public void setRebate(BigDecimal rebate) {
		this.rebate = rebate;
	}

	public Date getAuditTime() {
		return auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public BigDecimal getHistoricalRebate() {
		return historicalRebate;
	}

	public void setHistoricalRebate(BigDecimal historicalRebate) {
		this.historicalRebate = historicalRebate;
	}

	public String getInvitationCode() {
		return invitationCode;
	}

	public void setInvitationCode(String invitationCode) {
		this.invitationCode = invitationCode;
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

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
}

package com.gizwits.lease.coupon.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 活动，用户的动作记录，前端请求提交
 * </p>
 *
 * @author fuzball
 * @since 2020-06-01
 */
@TableName("coupon_user_action_log")
public class CouponUserActionLog extends Model<CouponUserActionLog> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 记录时间
     */
	private Date ctime;
    /**
     * 活动类型匹配ID
     */
	@TableField("active_id")
	private Integer activeId;
    /**
     * 购买活动ID
     */
	@TableField("buy_active_id")
	private Integer buyActiveId;
    /**
     * 活动名称
     */
	@TableField("active_name")
	private String activeName;
    /**
     * 城市
     */
	private String city;
    /**
     * 省份
     */
	private String province;
    /**
     * 1 点击   2 分享
     */
	private Integer type;
    /**
     * 动作说明
     */
	private String action;
    /**
     * 页面url
     */
	private String url;
    /**
     * 用户ID
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户类型  1 新用户   2老用户
     */
	@TableField("user_type")
	private Integer userType;
    /**
     * 用户手机号
     */
	private String mobile;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getActiveId() {
		return activeId;
	}

	public void setActiveId(Integer activeId) {
		this.activeId = activeId;
	}

	public Integer getBuyActiveId() {
		return buyActiveId;
	}

	public void setBuyActiveId(Integer buyActiveId) {
		this.buyActiveId = buyActiveId;
	}

	public String getActiveName() {
		return activeName;
	}

	public void setActiveName(String activeName) {
		this.activeName = activeName;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}

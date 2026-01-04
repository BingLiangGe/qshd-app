package com.gizwits.lease.user.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 内测用户
 * </p>
 *
 * @author Joke
 * @since 2018-05-30
 */
@TableName("test_user")
public class TestUser extends Model<TestUser> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 昵称（支持正则）
     */
	private String nickname;
    /**
     * 已交费用
     */
	private BigDecimal fee;
    /**
     * 参加内测的时间
     */
	@TableField("join_time")
	private Date joinTime;
    /**
     * 套餐到期时间
     */
	@TableField("time_package_valid_time")
	private Date timePackageValidTime;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 是否删除
     */
	@TableField("is_deleted")
	private Boolean isDeleted;
	/**
	 * 省
	 */
	private String province;
	/**
	 * 市
	 */
	private String city;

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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public Date getJoinTime() {
		return joinTime;
	}

	public void setJoinTime(Date joinTime) {
		this.joinTime = joinTime;
	}

	public Date getTimePackageValidTime() {
		return timePackageValidTime;
	}

	public void setTimePackageValidTime(Date timePackageValidTime) {
		this.timePackageValidTime = timePackageValidTime;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Boolean isIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}

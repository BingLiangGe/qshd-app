package com.gizwits.lease.company.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 内测用户
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
@TableName("company_user")
public class CompanyUser extends Model<CompanyUser> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 关联企业ID
     */
	@TableField("company_id")
	private Integer companyId;
    /**
     * 企业名称
     */
	@TableField("company_name")
	private String companyName;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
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
     * 备注
     */
	private String remark;
    /**
     * 省
     */
	private String province;
    /**
     * 市
     */
	private String city;

	/**
	 * 是否删除
	 */
	@TableField("pre_deleted")
	private Integer preDeleted;

	/**
	 * 押金类型（0=自费，1=代缴，2=延押）
	 *
	 * @Author 胡剑波（Bruce）
	 * @Date  2020/06/19 14:07
	 **/
	@TableField("deposit_type")
	private Integer depositType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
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

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Integer getPreDeleted() {
		return preDeleted;
	}

	public void setPreDeleted(Integer preDeleted) {
		this.preDeleted = preDeleted;
	}

	public Integer getDepositType() {
		return depositType;
	}

	public void setDepositType(Integer depositType) {
		this.depositType = depositType;
	}
}

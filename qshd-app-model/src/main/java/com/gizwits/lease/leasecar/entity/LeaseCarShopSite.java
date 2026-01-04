package com.gizwits.lease.leasecar.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 车电租赁商家站点表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-10 10:38:38
 */
@TableName("lease_car_shop_site")
public class LeaseCarShopSite implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 *
	 */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;

	/**
	 * 所属商家ID
	 */
	@TableField("shop_id")
	private Integer shopId;

	/**
	 * 站点名称
	 */
	@TableField("site_name")
	private String siteName;

	/**
	 * 联系人
	 */
	@TableField("contacts")
	private String contacts;

	/**
	 * 联系电话
	 */
	@TableField("mobile")
	private String mobile;

	/**
	 * 所属省
	 */
	@TableField("province")
	private String province;

	/**
	 * 所属市
	 */
	@TableField("city")
	private String city;

	/**
	 * 详细地址
	 */
	@TableField("address")
	private String address;

	/**
	 * 创建时间
	 */
	@TableField("ctime")
	private Date ctime;

	/**
	 * 更新时间
	 */
	@TableField("utime")
	private Date utime;

	/**
	 * 状态（0=有效，1=无效）默认0
	 */
	@TableField("status")
	private Integer status;

	/**
	 * 备注
	 */
	@TableField("remarks")
	private String remarks;

	/**
	 * 是否删除：0未删除 1已删除、默认0
	 */
	@TableField("is_deleted")
	private Integer isDeleted;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getShopId() {
		return shopId;
	}

	public void setShopId(Integer shopId) {
		this.shopId = shopId;
	}

	public String getSiteName() {
		return siteName;
	}

	public void setSiteName(String siteName) {
		this.siteName = siteName;
	}

	public String getContacts() {
		return contacts;
	}

	public void setContacts(String contacts) {
		this.contacts = contacts;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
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

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}
}

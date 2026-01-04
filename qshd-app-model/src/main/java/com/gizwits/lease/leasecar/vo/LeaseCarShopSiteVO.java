package com.gizwits.lease.leasecar.vo;

/**
 * 车电租赁商家站点表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-07 11:06:59
 */
public class LeaseCarShopSiteVO {

	/**
	 *
	 */
	private Integer id;

	/**
	 * 所属商家ID
	 */
	private Integer shopId;

	/**
	 * 站点名称
	 */
	private String siteName;

	/**
	 * 联系人
	 */
	private String contacts;

	/**
	 * 联系电话
	 */
	private String mobile;

	/**
	 * 所属省
	 */
	private String province;

	/**
	 * 所属市
	 */
	private String city;

	/**
	 * 详细地址
	 */
	private String address;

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
}

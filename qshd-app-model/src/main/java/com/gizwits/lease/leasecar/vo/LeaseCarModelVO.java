package com.gizwits.lease.leasecar.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 车电租赁车辆详情表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-07 11:06:59
 */
public class LeaseCarModelVO {

	/**
	 *
	 */
	private Integer id;

	/**
	 * 车辆名称
	 */
	private String carName;

	/**
	 * 所属省
	 */
	private String province;

	/**
	 * 所属市
	 */
	private String city;

	/**
	 * 原价
	 */
	private BigDecimal originalPrice;

	/**
	 * 售价
	 */
	private BigDecimal price;

	/**
	 * 租金
	 */
	private BigDecimal rent;

	/**
	 * 押金
	 */
	private BigDecimal deposit;

	/**
	 * 月卡金额
	 *
	 **/
	private BigDecimal timePackageAmount;

	/**
	 * 车辆图片（多个以“,”隔开）
	 */
	private String imgFiles;

	/**
	 * 所属商家
	 */
	private Integer shopId;
	/** 商家名称 */
	private String shopName;

	/**
	 * 库存
	 */
	private Integer stockNum;


	/**
	 *  状态（0=上架，1=下架）默认0
	 **/
	private Integer status;


	/**
	 * 商户在当前城市可用的站点
	 *
	 **/
	private List<LeaseCarShopSiteVO> shopSiteList;


	public BigDecimal getTimePackageAmount() {
		return timePackageAmount;
	}

	public void setTimePackageAmount(BigDecimal timePackageAmount) {
		this.timePackageAmount = timePackageAmount;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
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

	public List<LeaseCarShopSiteVO> getShopSiteList() {
		return shopSiteList;
	}

	public void setShopSiteList(List<LeaseCarShopSiteVO> shopSiteList) {
		this.shopSiteList = shopSiteList;
	}

	public Integer getShopId() {
		return shopId;
	}

	public void setShopId(Integer shopId) {
		this.shopId = shopId;
	}

	public String getShopName() {
		return shopName;
	}

	public void setShopName(String shopName) {
		this.shopName = shopName;
	}

	public Integer getStockNum() {
		return stockNum;
	}

	public void setStockNum(Integer stockNum) {
		this.stockNum = stockNum;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCarName() {
		return carName;
	}

	public void setCarName(String carName) {
		this.carName = carName;
	}

	public BigDecimal getOriginalPrice() {
		return originalPrice;
	}

	public void setOriginalPrice(BigDecimal originalPrice) {
		this.originalPrice = originalPrice;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public BigDecimal getRent() {
		return rent;
	}

	public void setRent(BigDecimal rent) {
		this.rent = rent;
	}

	public BigDecimal getDeposit() {
		return deposit;
	}

	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
	}

	public String getImgFiles() {
		return imgFiles;
	}

	public void setImgFiles(String imgFiles) {
		this.imgFiles = imgFiles;
	}
}

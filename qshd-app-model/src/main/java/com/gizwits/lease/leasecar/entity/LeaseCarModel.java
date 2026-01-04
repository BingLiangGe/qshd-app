package com.gizwits.lease.leasecar.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车电租赁车辆型号表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-10 10:38:38
 */
@TableName("lease_car_model")
public class LeaseCarModel implements Serializable {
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
	 * 车辆名称
	 */
	@TableField("car_name")
	private String carName;

	/**
	 * 原价
	 */
	@TableField("original_price")
	private BigDecimal originalPrice;

	/**
	 * 售价
	 */
	@TableField("price")
	private BigDecimal price;

	/**
	 * 租金
	 */
	@TableField("rent")
	private BigDecimal rent;

	/**
	 * 押金
	 */
	@TableField("deposit")
	private BigDecimal deposit;

	/**
	 * 逾期金额（天）
	 */
	@TableField("overdue_amount")
	private BigDecimal overdueAmount;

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
	 * 车辆图片（多个以“,”隔开）
	 */
	@TableField("img_files")
	private String imgFiles;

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
	 * 状态（0=上架，1=下架）默认0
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

	public BigDecimal getOverdueAmount() {
		return overdueAmount;
	}

	public void setOverdueAmount(BigDecimal overdueAmount) {
		this.overdueAmount = overdueAmount;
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

	public String getImgFiles() {
		return imgFiles;
	}

	public void setImgFiles(String imgFiles) {
		this.imgFiles = imgFiles;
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

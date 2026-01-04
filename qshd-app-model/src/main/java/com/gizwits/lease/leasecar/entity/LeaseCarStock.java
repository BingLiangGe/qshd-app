package com.gizwits.lease.leasecar.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * 车电租赁车辆库存表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-10 10:38:37
 */
@TableName("lease_car_stock")
public class LeaseCarStock implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 *
	 */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;

	/**
	 * 车辆型号ID
	 */
	@TableField("car_id")
	private Integer carId;

	/**
	 * 车架号
	 */
	@TableField("car_no")
	private String carNo;

	/**
	 * 租赁或售卖后绑定的用户id
	 */
	@TableField("user_id")
	private Integer userId;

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
	 * 状态（0=在库，1=已租，2=已售, 3=下架）默认0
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

	public Integer getCarId() {
		return carId;
	}

	public void setCarId(Integer carId) {
		this.carId = carId;
	}

	public String getCarNo() {
		return carNo;
	}

	public void setCarNo(String carNo) {
		this.carNo = carNo;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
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

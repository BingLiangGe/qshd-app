package com.gizwits.lease.order.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.FieldStrategy;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 订单归还时的电池信息
 * </p>
 *
 * @author jw
 * @since 2020-03-09
 */
@TableName("order_base_return_battery_info")
public class OrderBaseReturnBatteryInfo extends Model<OrderBaseReturnBatteryInfo> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
	/**
	 * 对应的订单order_no
	 */
	@TableField("order_no")
	private String orderNo;
    /**
     * 添加时间
     */
	private Date ctime;
	/**
	 * 归还名称
	 */
	@TableField("return_cabinet_name")
	private String returnCabinetName;
	/**
	 * 归还mac
	 */
	@TableField("return_cabinet_mac")
	private String returnCabinetMac;
	/**
	 * 归还仓门号
	 */
	@TableField("return_cabinet_index")
	private Integer returnCabinetIndex;
	/**
	 * 电池条码
	 */
	@TableField("bar_sn")
	private String batterySn;
	/** 租借时长（分钟  归还时间 - 创建时间） */
	@TableField(value = "rental_duration",validate= FieldStrategy.IGNORED)
	private Double rentalDuration;
	/**
	 * 电池电量百分比
	 */
	@TableField("bat_soc")
	private Integer batSoc;
    /**
     * 服务方名称
     */
	@TableField("service_mode_name")
	private String serviceModeName;
    /**
     * 用户ID
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户姓名
     */
	@TableField("user_name")
	private String userName;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getReturnCabinetName() {
		return returnCabinetName;
	}

	public void setReturnCabinetName(String returnCabinetName) {
		this.returnCabinetName = returnCabinetName;
	}

	public String getReturnCabinetMac() {
		return returnCabinetMac;
	}

	public void setReturnCabinetMac(String returnCabinetMac) {
		this.returnCabinetMac = returnCabinetMac;
	}

	public Integer getReturnCabinetIndex() {
		return returnCabinetIndex;
	}

	public void setReturnCabinetIndex(Integer returnCabinetIndex) {
		this.returnCabinetIndex = returnCabinetIndex;
	}

	public String getBatterySn() {
		return batterySn;
	}

	public void setBatterySn(String batterySn) {
		this.batterySn = batterySn;
	}

	public Double getRentalDuration() {
		return rentalDuration;
	}

	public void setRentalDuration(Double rentalDuration) {
		this.rentalDuration = rentalDuration;
	}

	public Integer getBatSoc() {
		return batSoc;
	}

	public void setBatSoc(Integer batSoc) {
		this.batSoc = batSoc;
	}

	public String getServiceModeName() {
		return serviceModeName;
	}

	public void setServiceModeName(String serviceModeName) {
		this.serviceModeName = serviceModeName;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	@Override
	public String toString() {
		return "OrderBaseReturnBatteryInfo{" +
				"id=" + id +
				", orderNo='" + orderNo + '\'' +
				", ctime=" + ctime +
				", returnCabinetName='" + returnCabinetName + '\'' +
				", returnCabinetMac='" + returnCabinetMac + '\'' +
				", returnCabinetIndex=" + returnCabinetIndex +
				", batterySn='" + batterySn + '\'' +
				", rentalDuration=" + rentalDuration +
				", batSoc=" + batSoc +
				", serviceModeName='" + serviceModeName + '\'' +
				", userId=" + userId +
				", userName='" + userName + '\'' +
				'}';
	}

	@Override
	protected Serializable pkVal() {
		return null;
	}
}
